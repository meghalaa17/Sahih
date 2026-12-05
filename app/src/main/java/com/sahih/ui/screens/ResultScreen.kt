package com.sahih.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dangerous
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.sahih.AppViewModel
import com.sahih.ExplainState
import com.sahih.engine.Lang
import com.sahih.engine.LinkCheckOutcome
import com.sahih.engine.RiskLevel
import com.sahih.engine.RiskResult
import com.sahih.engine.TextLanguage
import com.sahih.i18n.LocalLang
import com.sahih.i18n.tr
import com.sahih.ui.components.BigButton
import com.sahih.ui.components.InfoCard
import com.sahih.ui.components.SahihScreen
import com.sahih.ui.components.SecondaryButton
import com.sahih.ui.theme.InkMuted
import com.sahih.ui.theme.NavySoft
import com.sahih.ui.theme.levelColor
import com.sahih.ui.theme.levelSoft

/** FR04.8-FR04.12: the result, its reasons, Ask my family, Read aloud and Explain more. */
@Composable
fun ResultScreen(vm: AppViewModel, onBack: () -> Unit, onAskFamily: () -> Unit, onStopThink: () -> Unit, onCheckAnother: () -> Unit) {
    val r = vm.result ?: return
    val lang = LocalLang.current
    val speech = speechFor(r, lang)

    SahihScreen(tr("Keputusan", "Result"), onBack, speakText = speech, onSpeak = vm::speak) {
        LevelBanner(r)
        Text(tr(r.summary), style = MaterialTheme.typography.titleMedium)

        // FR04.10: on every result
        BigButton(tr("Tanya keluarga", "Ask my family"), onAskFamily, icon = Icons.Filled.FamilyRestroom)
        SecondaryButton(tr("Baca kuat", "Read aloud"), { vm.speak(speech) }, icon = Icons.AutoMirrored.Filled.VolumeUp)

        InfoCard {
            Text(tr("Kenapa?", "Why?"), style = MaterialTheme.typography.titleMedium)
            if (r.reasons.isEmpty()) {
                Text(tr("Tiada tanda khusus dijumpai.", "No specific signs were found."), style = MaterialTheme.typography.bodyLarge)
            }
            r.reasons.take(5).forEach { reason ->
                Row {
                    Text("•  ", style = MaterialTheme.typography.bodyLarge)
                    Text(tr(reason.text), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }

        CheckDetails(r)

        // FR04.11-12: optional AI explanation, only when turned on with consent.
        if (vm.settings.aiExplanationOn) ExplainSection(vm)

        if (r.level != RiskLevel.LOW) {
            SecondaryButton(tr("Berhenti dan fikir", "Stop and Think"), onStopThink)
        }
        SecondaryButton(tr("Semak benda lain", "Check something else"), onCheckAnother, icon = Icons.Filled.Refresh)
    }
}

@Composable
private fun LevelBanner(r: RiskResult) {
    val color = levelColor(r.level)
    val icon = when (r.level) {
        RiskLevel.HIGH -> Icons.Filled.Dangerous
        RiskLevel.CAUTION -> Icons.Filled.Warning
        RiskLevel.LOW -> Icons.Filled.CheckCircle
    }
    Row(
        Modifier.fillMaxWidth().background(color, RoundedCornerShape(24.dp)).padding(20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(56.dp))
        Spacer(Modifier.width(16.dp))
        Text(tr(r.level.label), style = MaterialTheme.typography.headlineMedium, color = Color.White)
    }
}

@Composable
private fun CheckDetails(r: RiskResult) {
    InfoCard(color = levelSoft(r.level)) {
        Text(tr("Apa yang disemak", "What was checked"), style = MaterialTheme.typography.titleMedium)
        val linkLine = when (val l = r.linkCheck) {
            is LinkCheckOutcome.Listed -> tr("Pautan: disenaraikan oleh Google Safe Browsing.", "Links: listed by Google Safe Browsing.")
            LinkCheckOutcome.NotListed -> tr("Pautan: tidak ada dalam senarai bahaya Google (bukan jaminan).", "Links: not on Google's danger lists (not a guarantee).")
            is LinkCheckOutcome.NotChecked -> tr(l.why)
            LinkCheckOutcome.NoLinks -> tr("Pautan: tiada.", "Links: none.")
        }
        Text("• " + tr("Peraturan dalam telefon: ${r.rulePoints} mata.", "Rules on your phone: ${r.rulePoints} points."), style = MaterialTheme.typography.bodyMedium)
        val model = r.modelScore?.let { "%.2f".format(it) } ?: "-"
        Text(
            "• " + if (r.modelIsDemo) tr("Model AI dalam telefon (demo, belum dilatih): $model", "On-phone AI model (demo, not yet trained): $model")
            else tr("Model AI dalam telefon: $model", "On-phone AI model: $model"),
            style = MaterialTheme.typography.bodyMedium,
        )
        Text("• $linkLine", style = MaterialTheme.typography.bodyMedium)
        val langName = when (r.language) {
            TextLanguage.MALAY -> "Bahasa Malaysia"
            TextLanguage.ENGLISH -> "English"
            TextLanguage.MIXED -> tr("Campuran", "Mixed")
            TextLanguage.UNKNOWN -> "-"
        }
        Text("• " + tr("Bahasa mesej: $langName", "Message language: $langName"), style = MaterialTheme.typography.bodyMedium)
        Text(
            tr("Semakan nombor guna data tempatan Sahih, bukan semakan polis atau bank.", "Number checks use Sahih's local data, not a police or bank lookup."),
            style = MaterialTheme.typography.bodyMedium, color = InkMuted,
        )
    }
}

@Composable
private fun ExplainSection(vm: AppViewModel) {
    when (val e = vm.explain) {
        ExplainState.Idle -> SecondaryButton(tr("Terangkan lagi (AI)", "Explain more (AI)"), vm::explainMore, icon = Icons.Filled.AutoAwesome)
        ExplainState.Loading -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CircularProgressIndicator()
            Text(tr("Sedang menyediakan penjelasan… tunggu sebentar.", "Preparing an explanation… please wait."), style = MaterialTheme.typography.bodyLarge)
        }
        is ExplainState.Done -> InfoCard(color = NavySoft) {
            Text(
                if (e.isDemo) tr("Penjelasan AI (demo, tiada kunci AI)", "AI explanation (demo, no AI key set)")
                else tr("Penjelasan AI", "AI explanation"),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(e.text, style = MaterialTheme.typography.bodyLarge)
            Text(
                tr("Penjelasan AI mungkin ada kesilapan. Ia tidak mengubah tahap risiko.", "AI explanations may contain mistakes. It does not change the risk level."),
                style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic, color = InkMuted,
            )
            SecondaryButton(tr("Baca kuat", "Read aloud"), { vm.speak(e.text) }, icon = Icons.AutoMirrored.Filled.VolumeUp)
        }
        is ExplainState.Failed -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                if (e.offline) tr("Tiada internet. Keputusan di atas masih betul.", "No internet. The result above still stands.")
                else tr("Penjelasan tidak dapat dibuat sekarang.", "The explanation could not be made right now."),
                style = MaterialTheme.typography.bodyLarge,
            )
            SecondaryButton(tr("Cuba lagi", "Try again"), vm::explainMore)
        }
    }
}

fun speechFor(r: RiskResult, lang: Lang): String =
    buildString {
        append(r.level.label.get(lang)).append(". ")
        append(r.summary.get(lang)).append(" ")
        r.reasons.take(3).forEach { append(it.text.get(lang)).append(" ") }
    }
