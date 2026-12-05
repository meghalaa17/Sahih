package com.sahih

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sahih.ai.Explainers
import com.sahih.ai.MlKitLanguageDetector
import com.sahih.ai.OcrReader
import com.sahih.ai.SafeBrowsingLinkChecker
import com.sahih.ai.Speaker
import com.sahih.ai.TfliteScamClassifier
import com.sahih.data.Actions
import com.sahih.data.NewsItem
import com.sahih.data.NewsRepository
import com.sahih.data.ScamDetails
import com.sahih.data.Settings
import com.sahih.data.SettingsStore
import com.sahih.data.TrustedContact
import com.sahih.engine.HybridRiskChecker
import com.sahih.engine.RiskResult
import kotlinx.coroutines.launch

/** Explain more state (FR04.11). */
sealed class ExplainState {
    object Idle : ExplainState()
    object Loading : ExplainState()
    data class Done(val text: String, val isDemo: Boolean) : ExplainState()
    data class Failed(val offline: Boolean) : ExplainState()
}

sealed class AlertsState {
    object Loading : AlertsState()
    data class Ready(val items: List<NewsItem>, val offline: Boolean) : AlertsState()
}

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val store = SettingsStore(app)
    val speaker = Speaker(app)

    var settings by mutableStateOf(store.load())
        private set

    fun update(change: (Settings) -> Settings) {
        settings = change(settings)
        store.save(settings)
    }

    // ---------- Trusted contacts (FR01.2, FR01.3) ----------
    fun upsertContact(c: TrustedContact) = update { s ->
        val list = if (s.contacts.any { it.id == c.id }) s.contacts.map { if (it.id == c.id) c else it }
        else (s.contacts + c).take(MAX_CONTACTS)
        s.copy(contacts = list, mainContactId = s.mainContactId ?: c.id)
    }

    fun removeContact(id: String) = update { s ->
        val list = s.contacts.filterNot { it.id == id }
        s.copy(contacts = list, mainContactId = if (s.mainContactId == id) list.firstOrNull()?.id else s.mainContactId)
    }

    // ---------- Check something (UR04) ----------
    private val checker by lazy {
        HybridRiskChecker(
            languageDetector = MlKitLanguageDetector(),
            classifier = TfliteScamClassifier.create(app),
            linkChecker = SafeBrowsingLinkChecker(BuildConfig.SAFE_BROWSING_API_KEY) { Actions.isOnline(app) },
        )
    }
    private val explainer by lazy { Explainers.create(BuildConfig.LLM_API_KEY, BuildConfig.LLM_MODEL) }

    var input by mutableStateOf("")
    /** True while waiting for the senior to confirm OCR text (FR04.2). */
    var fromPhoto by mutableStateOf(false)
    var ocrBusy by mutableStateOf(false)
        private set
    var ocrEmpty by mutableStateOf(false)
        private set
    var checking by mutableStateOf(false)
        private set
    var result by mutableStateOf<RiskResult?>(null)
        private set
    var explain by mutableStateOf<ExplainState>(ExplainState.Idle)
        private set

    fun newCheck() {
        input = ""; fromPhoto = false; ocrEmpty = false; result = null; explain = ExplainState.Idle
    }

    fun readPhoto(uri: Uri) = runOcr { OcrReader.read(getApplication(), uri) }
    fun readPhoto(bitmap: Bitmap) = runOcr { OcrReader.read(bitmap) }

    private fun runOcr(block: suspend () -> String) {
        viewModelScope.launch {
            ocrBusy = true; ocrEmpty = false
            val text = runCatching { block() }.getOrDefault("")
            ocrBusy = false
            if (text.isBlank()) ocrEmpty = true else { input = text; fromPhoto = true }
        }
    }

    fun runCheck(onDone: (RiskResult) -> Unit) {
        val text = input
        if (text.isBlank() || checking) return
        viewModelScope.launch {
            checking = true
            explain = ExplainState.Idle
            val r = checker.check(text)
            result = r
            checking = false
            onDone(r)
        }
    }

    fun explainMore() {
        val r = result ?: return
        val online = Actions.isOnline(getApplication())
        if (!online && !explainer.isDemo) { explain = ExplainState.Failed(offline = true); return }
        viewModelScope.launch {
            explain = ExplainState.Loading
            explain = runCatching {
                val masked = Explainers.maskFor(r, settings.contacts.map { it.name })
                ExplainState.Done(explainer.explain(masked, r, settings.lang), explainer.isDemo)
            }.getOrElse { ExplainState.Failed(offline = false) }
        }
    }

    // ---------- Scam alerts (UR08) ----------
    private val news = NewsRepository()
    var alerts by mutableStateOf<AlertsState>(AlertsState.Ready(store.loadAlerts(), offline = false))
        private set

    fun refreshAlerts() {
        viewModelScope.launch {
            val cached = store.loadAlerts()
            if (cached.isEmpty()) alerts = AlertsState.Loading
            alerts = runCatching { news.getScamNews(settings.lang) }
                .onSuccess { if (it.isNotEmpty()) store.saveAlerts(it) }
                .map { AlertsState.Ready(it.ifEmpty { cached }, offline = false) }
                .getOrElse { AlertsState.Ready(cached, offline = true) }
        }
    }

    // ---------- Emergency details (FR07.4) ----------
    fun saveDetails(d: ScamDetails) = update { it.copy(scamDetails = d) }

    // ---------- Read aloud (FR10.1) ----------
    fun speak(text: String) = speaker.speak(text, settings.lang)

    override fun onCleared() {
        speaker.shutdown()
        super.onCleared()
    }

    companion object { const val MAX_CONTACTS = 5 }
}
