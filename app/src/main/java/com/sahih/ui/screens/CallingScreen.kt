package com.sahih.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import com.sahih.AppViewModel
import com.sahih.callshield.CallShieldRole
import com.sahih.data.Actions
import com.sahih.engine.LocalRiskEngine
import com.sahih.i18n.tr
import com.sahih.ui.components.BigButton
import com.sahih.ui.components.InfoCard
import com.sahih.ui.components.RuleRow
import com.sahih.ui.components.SahihScreen
import com.sahih.ui.components.SecondaryButton
import com.sahih.ui.theme.Calm
import com.sahih.ui.theme.CalmSoft
import com.sahih.ui.theme.Danger
import com.sahih.ui.theme.DangerSoft
import com.sahih.ui.theme.InkMuted
import com.sahih.ui.theme.WarnSoft

/** FR03.5: "Someone is calling me" with the three rules, Call my family and a number check. */
@Composable
fun CallingScreen(vm: AppViewModel, onBack: () -> Unit, onStopThink: () -> Unit, onDemoWarning: () -> Unit, onNoContact: () -> Unit) {
    val context = LocalContext.current
    val r1 = tr("Polis, bank dan mahkamah tidak akan minta anda pindahkan wang.", "Police, banks and courts will never ask you to transfer money.")
    val r2 = tr("Jangan beri OTP, TAC atau PIN kepada sesiapa.", "Never give your OTP, TAC or PIN to anyone.")
    val r3 = tr("Jika ragu, letak telefon dan telefon keluarga.", "If unsure, hang up and call family.")
    SahihScreen(tr("Ada orang telefon saya", "Someone is calling me"), onBack, speakText = "$r1 $r2 $r3", onSpeak = vm::speak) {
        RuleRow(1, r1, color = Danger)
        RuleRow(2, r2, color = Danger)
        RuleRow(3, r3, color = Calm)
        val main = vm.settings.mainContact
        BigButton(
            if (main != null) tr("Telefon ${main.name}", "Call ${main.name}") else tr("Telefon keluarga saya", "Call my family"),
            { if (main != null) Actions.dial(context, main.phone) else onNoContact() },
            icon = Icons.Filled.Call, color = Calm, tall = true,
        )
        SecondaryButton(tr("Berhenti dan fikir", "Stop and Think"), onStopThink, icon = Icons.Filled.PanTool)

        var number by remember { mutableStateOf("") }
        var checked by remember { mutableStateOf<Boolean?>(null) }
        InfoCard {
            Text(tr("Semak nombor pemanggil", "Check the caller's number"), style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = number, onValueChange = { number = it; checked = null },
                modifier = Modifier.fillMaxWidth(), textStyle = MaterialTheme.typography.bodyLarge,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                placeholder = { Text("012-345 6789", style = MaterialTheme.typography.bodyLarge) },
            )
            SecondaryButton(tr("Semak nombor", "Check number"), { checked = LocalRiskEngine.isRiskyNumber(number) }, icon = Icons.Filled.Search)
            when (checked) {
                true -> InfoCard(color = DangerSoft) {
                    Text(tr("Nombor ini ada dalam senarai nombor berisiko Sahih. Letak telefon.", "This number is in Sahih's risky-number list. Hang up."), style = MaterialTheme.typography.bodyLarge)
                }
                false -> InfoCard(color = CalmSoft) {
                    Text(tr("Tiada rekod dijumpai. Ini BUKAN bukti ia selamat.", "No record found. This is NOT proof that it is safe."), style = MaterialTheme.typography.bodyLarge)
                }
                null -> Unit
            }
            Text(tr("Data tempatan Sahih, bukan semakan polis atau bank.", "Sahih's local data, not a police or bank lookup."), style = MaterialTheme.typography.bodyMedium, color = InkMuted)
        }

        InfoCard(color = WarnSoft) {
            val on = CallShieldRole.isHeld(context)
            Text(
                if (on) tr("Perisai Panggilan: HIDUP", "Call Shield: ON") else tr("Perisai Panggilan: MATI", "Call Shield: OFF"),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                tr("Bila hidup, Sahih memberi amaran apabila nombor berisiko menelefon. Sahih tidak sekat panggilan.",
                    "When on, Sahih warns you when a risky number calls. Sahih never blocks the call."),
                style = MaterialTheme.typography.bodyMedium,
            )
            SecondaryButton(tr("Lihat contoh amaran (demo)", "See a sample warning (demo)"), onDemoWarning)
        }
    }
}
