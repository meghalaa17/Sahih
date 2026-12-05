package com.sahih.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.sahih.AppViewModel
import com.sahih.data.Actions
import com.sahih.engine.Lang
import com.sahih.engine.RiskResult
import com.sahih.i18n.LocalLang
import com.sahih.i18n.tr
import com.sahih.ui.components.BigButton
import com.sahih.ui.components.InfoCard
import com.sahih.ui.components.SahihScreen
import com.sahih.ui.components.SecondaryButton
import com.sahih.ui.theme.Calm
import com.sahih.ui.theme.InkMuted

/**
 * UR06 / FR06.1-FR06.4: send the result to a trusted contact. Result screen -> this screen
 * -> WhatsApp is two taps (NFR05). The senior presses Send in WhatsApp/SMS (SR04).
 */
@Composable
fun AskFamilyScreen(vm: AppViewModel, onBack: () -> Unit, onSetup: () -> Unit) {
    val context = LocalContext.current
    val lang = LocalLang.current
    val r = vm.result
    val msg = if (r != null) familyMessage(r, lang) else tr("Boleh tolong saya semak sesuatu?", "Can you help me check something?")
    val main = vm.settings.mainContact

    SahihScreen(tr("Tanya keluarga", "Ask my family"), onBack, speakText = msg, onSpeak = vm::speak) {
        if (main == null) {
            // FR06.4
            InfoCard {
                Text(tr("Belum ada ahli keluarga disimpan. Minta penolong anda sediakan.", "No family member saved yet. Ask a helper to set one up."), style = MaterialTheme.typography.bodyLarge)
                BigButton(tr("Sediakan keluarga", "Set up family"), onSetup)
            }
        } else {
            BigButton(tr("WhatsApp ${main.name}", "WhatsApp ${main.name}"), { Actions.whatsApp(context, main.phone, msg) }, icon = Icons.AutoMirrored.Filled.Chat, color = Calm, tall = true)
            BigButton(tr("SMS ${main.name}", "SMS ${main.name}"), { Actions.sms(context, main.phone, msg) }, icon = Icons.Filled.Sms)
            SecondaryButton(tr("Telefon ${main.name}", "Call ${main.name}"), { Actions.dial(context, main.phone) }, icon = Icons.Filled.Call)
            vm.settings.contacts.filter { it.id != main.id }.forEach { c ->
                SecondaryButton(tr("WhatsApp ${c.name}", "WhatsApp ${c.name}"), { Actions.whatsApp(context, c.phone, msg) }, icon = Icons.AutoMirrored.Filled.Chat)
            }
        }
        SecondaryButton(tr("Hantar guna aplikasi lain", "Send with another app"), { Actions.share(context, msg, "Sahih") }, icon = Icons.AutoMirrored.Filled.Send)
        InfoCard {
            Text(tr("Mesej yang akan dihantar", "Message that will be sent"), style = MaterialTheme.typography.titleMedium)
            Text(msg, style = MaterialTheme.typography.bodyMedium, color = InkMuted)
        }
    }
}

/** FR06.2: risk level, main reasons and the checked text. */
fun familyMessage(r: RiskResult, lang: Lang): String = buildString {
    if (lang == Lang.MS) {
        append("Salam, boleh tolong semak? Sahih kata: ${r.level.label.ms}.\n")
        append("Sebab: ")
    } else {
        append("Hi, can you help me check this? Sahih says: ${r.level.label.en}.\n")
        append("Reasons: ")
    }
    append(r.reasons.take(3).joinToString(" ") { it.text.get(lang) })
    append(if (lang == Lang.MS) "\n\nMesej yang saya terima:\n" else "\n\nThe message I got:\n")
    append(r.checkedText.take(600))
}
