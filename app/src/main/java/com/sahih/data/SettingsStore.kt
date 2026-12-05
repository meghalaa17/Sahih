package com.sahih.data

import android.content.Context
import com.sahih.engine.Lang
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class TrustedContact(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val relationship: String,
    val phone: String,
)

enum class TextSize(val scale: Float) { LARGE(1.0f), EXTRA_LARGE(1.25f) }

data class ScamDetails(
    val whatHappened: String = "",
    val scammerNumber: String = "",
    val amount: String = "",
    val accountTo: String = "",
    val dateTime: String = "",
)

data class Settings(
    val onboarded: Boolean = false,
    val lang: Lang = Lang.MS,                 // DR07
    val textSize: TextSize = TextSize.LARGE,
    val contacts: List<TrustedContact> = emptyList(),
    val mainContactId: String? = null,
    val bankHotline: String = "",
    val readAloudAuto: Boolean = false,
    val aiExplanationOn: Boolean = false,     // FR01.8 / SR08: off by default
    val completedLessons: Set<String> = emptySet(),
    val scamDetails: ScamDetails = ScamDetails(),
) {
    val mainContact: TrustedContact?
        get() = contacts.firstOrNull { it.id == mainContactId } ?: contacts.firstOrNull()
}

/**
 * FR01.7 / SR02: settings, trusted contacts and the emergency details summary,
 * kept in app-private SharedPreferences. Checked messages are not stored.
 */
class SettingsStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("sahih_settings", Context.MODE_PRIVATE)

    fun load(): Settings = Settings(
        onboarded = prefs.getBoolean("onboarded", false),
        lang = if (prefs.getString("lang", "ms") == "en") Lang.EN else Lang.MS,
        textSize = runCatching { TextSize.valueOf(prefs.getString("textSize", "LARGE")!!) }.getOrDefault(TextSize.LARGE),
        contacts = parseContacts(prefs.getString("contacts", "[]")!!),
        mainContactId = prefs.getString("mainContactId", null),
        bankHotline = prefs.getString("bankHotline", "")!!,
        readAloudAuto = prefs.getBoolean("readAloudAuto", false),
        aiExplanationOn = prefs.getBoolean("aiExplanationOn", false),
        completedLessons = prefs.getStringSet("completedLessons", emptySet())!!.toSet(),
        scamDetails = parseDetails(prefs.getString("scamDetails", "{}")!!),
    )

    fun save(s: Settings) {
        prefs.edit()
            .putBoolean("onboarded", s.onboarded)
            .putString("lang", s.lang.code)
            .putString("textSize", s.textSize.name)
            .putString("contacts", JSONArray(s.contacts.map {
                JSONObject().put("id", it.id).put("name", it.name).put("relationship", it.relationship).put("phone", it.phone)
            }).toString())
            .putString("mainContactId", s.mainContactId)
            .putString("bankHotline", s.bankHotline)
            .putBoolean("readAloudAuto", s.readAloudAuto)
            .putBoolean("aiExplanationOn", s.aiExplanationOn)
            .putStringSet("completedLessons", s.completedLessons)
            .putString("scamDetails", JSONObject()
                .put("whatHappened", s.scamDetails.whatHappened)
                .put("scammerNumber", s.scamDetails.scammerNumber)
                .put("amount", s.scamDetails.amount)
                .put("accountTo", s.scamDetails.accountTo)
                .put("dateTime", s.scamDetails.dateTime)
                .toString())
            .apply()
    }

    // Scam alert cache for offline use (FR08.3)
    fun saveAlerts(items: List<NewsItem>) {
        prefs.edit().putString("alerts", JSONArray(items.map {
            JSONObject().put("title", it.title).put("link", it.link).put("source", it.source).put("pubDate", it.pubDate)
        }).toString()).apply()
    }

    fun loadAlerts(): List<NewsItem> = runCatching {
        val arr = JSONArray(prefs.getString("alerts", "[]"))
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            NewsItem(o.optString("title"), o.optString("link"), o.optString("source"), o.optString("pubDate"))
        }
    }.getOrDefault(emptyList())

    private fun parseContacts(json: String): List<TrustedContact> = runCatching {
        val arr = JSONArray(json)
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            TrustedContact(o.getString("id"), o.getString("name"), o.optString("relationship"), o.getString("phone"))
        }
    }.getOrDefault(emptyList())

    private fun parseDetails(json: String): ScamDetails = runCatching {
        val o = JSONObject(json)
        ScamDetails(o.optString("whatHappened"), o.optString("scammerNumber"), o.optString("amount"), o.optString("accountTo"), o.optString("dateTime"))
    }.getOrDefault(ScamDetails())
}
