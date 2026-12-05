package com.sahih.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import com.sahih.AppViewModel
import com.sahih.data.Actions
import com.sahih.data.ScamDetails
import com.sahih.engine.Lang
import com.sahih.i18n.LocalLang
import com.sahih.i18n.tr
import com.sahih.ui.components.BigButton
import com.sahih.ui.components.IconBadge
import com.sahih.ui.components.InfoCard
import com.sahih.ui.components.SahihScreen
import com.sahih.ui.components.SecondaryButton
import com.sahih.ui.theme.Calm
import com.sahih.ui.theme.Danger
import com.sahih.ui.theme.InkMuted
import com.sahih.ui.theme.Navy
import com.sahih.ui.theme.Sos
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * UR07 / FR07.1-FR07.6: one step per screen in the official order (DR02):
 * 1 call your bank, 2 call NSRC 997, 3 tell your family, 4 record details, 5 summary.
 */
@Composable
fun ScammedScreen(vm: AppViewModel, onExit: () -> Unit, onSetup: () -> Unit) {
    var step by rememberSaveable { mutableIntStateOf(1) }
    val context = LocalContext.current
    val lang = LocalLang.current
    val back: () -> Unit = { if (step > 1) step-- else onExit() }

    when (step) {
        1 -> {
            val t = tr("Langkah 1: Telefon bank anda", "Step 1: Call your bank")
            val body = tr(
                "Telefon bank anda SEKARANG supaya mereka boleh menyekat transaksi. Guna nombor di belakang kad bank anda.",
                "Call your bank NOW so they can block the transactions. Use the number on the back of your bank card.",
            )
            var hotline by rememberSaveable { mutableStateOf(vm.settings.bankHotline) }
            StepScaffold(vm, t, body, step, back) {
                IconBadge(Icons.Filled.AccountBalance, Navy)
                Text(body, style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = hotline, onValueChange = { hotline = it },
                    label = { Text(tr("Nombor talian bank", "Bank hotline number")) },
                    modifier = Modifier.fillMaxWidth(), textStyle = MaterialTheme.typography.bodyLarge,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                )
                BigButton(tr("Telefon bank saya", "Call my bank"), {
                    if (hotline != vm.settings.bankHotline) vm.update { it.copy(bankHotline = hotline) }
                    Actions.dial(context, hotline)
                }, icon = Icons.Filled.Call, color = Danger, tall = true, enabled = hotline.isNotBlank())
                SecondaryButton(tr("Seterusnya", "Next"), { step = 2 }, icon = Icons.AutoMirrored.Filled.ArrowForward)
            }
        }
        2 -> {
            val t = tr("Langkah 2: Telefon NSRC 997", "Step 2: Call NSRC 997")
            val body = tr(
                "NSRC (Pusat Respons Scam Kebangsaan) boleh membantu mengesan dan menyekat wang anda. Telefon 997 secepat mungkin.",
                "NSRC (National Scam Response Centre) can help trace and freeze your money. Call 997 as soon as you can.",
            )
            StepScaffold(vm, t, body, step, back) {
                Text(body, style = MaterialTheme.typography.titleMedium)
                BigButton(tr("Telefon 997", "Call 997"), { Actions.dial(context, Actions.NSRC) }, icon = Icons.Filled.Call, color = Danger, tall = true)
                SecondaryButton(tr("Seterusnya", "Next"), { step = 3 }, icon = Icons.AutoMirrored.Filled.ArrowForward)
            }
        }
        3 -> {
            val t = tr("Langkah 3: Beritahu keluarga", "Step 3: Tell your family")
            val body = tr(
                "Anda tidak bersalah. Penipu sangat licik. Beritahu keluarga supaya mereka boleh membantu.",
                "It is not your fault. Scammers are very clever. Tell your family so they can help.",
            )
            val main = vm.settings.mainContact
            StepScaffold(vm, t, body, step, back) {
                Text(body, style = MaterialTheme.typography.titleMedium)
                if (main != null) {
                    BigButton(tr("Telefon ${main.name}", "Call ${main.name}"), { Actions.dial(context, main.phone) }, icon = Icons.Filled.Call, color = Calm, tall = true)
                    val m = tr("Saya rasa saya telah ditipu. Boleh tolong saya?", "I think I have been scammed. Can you help me?")
                    SecondaryButton(tr("WhatsApp ${main.name}", "WhatsApp ${main.name}"), { Actions.whatsApp(context, main.phone, m) }, icon = Icons.AutoMirrored.Filled.Chat)
                } else {
                    Text(tr("Belum ada ahli keluarga disimpan.", "No family member saved yet."), style = MaterialTheme.typography.bodyLarge)
                    SecondaryButton(tr("Sediakan keluarga", "Set up family"), onSetup)
                }
                SecondaryButton(tr("Seterusnya: catat butiran", "Next: write down details"), { step = 4 }, icon = Icons.AutoMirrored.Filled.ArrowForward)
            }
        }
        4 -> {
            val t = tr("Langkah 4: Catat butiran", "Step 4: Write down details")
            val body = tr("Isi apa yang anda tahu. Ia membantu bank, polis dan keluarga.", "Fill in what you know. It helps the bank, police and family.")
            var d by rememberSaveable(stateSaver = detailsSaver) { mutableStateOf(vm.settings.scamDetails) }
            LaunchedEffect(Unit) {
                if (d.dateTime.isBlank()) d = d.copy(dateTime = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US).format(Date()))
            }
            StepScaffold(vm, t, body, step, back) {
                Text(body, style = MaterialTheme.typography.bodyLarge)
                Field(tr("Apa yang berlaku?", "What happened?"), d.whatHappened, minLines = 3) { d = d.copy(whatHappened = it) }
                Field(tr("Nombor telefon penipu", "Scammer's phone number"), d.scammerNumber, KeyboardType.Phone) { d = d.copy(scammerNumber = it) }
                Field(tr("Jumlah wang (RM)", "Amount (RM)"), d.amount, KeyboardType.Decimal) { d = d.copy(amount = it) }
                Field(tr("Nombor akaun yang menerima wang", "Account number the money went to"), d.accountTo, KeyboardType.Number) { d = d.copy(accountTo = it) }
                Field(tr("Tarikh dan masa", "Date and time"), d.dateTime) { d = d.copy(dateTime = it) }
                BigButton(tr("Simpan dan lihat ringkasan", "Save and see summary"), { vm.saveDetails(d); step = 5 }, icon = Icons.Filled.Save)
            }
        }
        else -> {
            val summary = detailsSummary(vm.settings.scamDetails, lang)
            StepScaffold(vm, tr("Ringkasan butiran", "Details summary"), summary, 5, back) {
                InfoCard { Text(summary, style = MaterialTheme.typography.bodyLarge) }
                Text(
                    tr("Sahih tidak menghantar ini ke mana-mana. Anda pilih untuk berkongsi.", "Sahih does not send this anywhere. You choose whether to share it."),
                    style = MaterialTheme.typography.bodyMedium, color = InkMuted,
                )
                BigButton(tr("Kongsi ringkasan", "Share summary"), { Actions.share(context, summary, "Sahih") }, icon = Icons.AutoMirrored.Filled.Send)
                // FR07.6
                SecondaryButton(tr("Lapor laman web penipuan (MCMC)", "Report a scam website (MCMC)"), { Actions.openUrl(context, Actions.MCMC_ADUAN) }, icon = Icons.Filled.Public)
                SecondaryButton(tr("Selesai", "Done"), onExit)
            }
        }
    }
}

@Composable
private fun StepScaffold(vm: AppViewModel, title: String, speak: String, step: Int, onBack: () -> Unit, content: @Composable () -> Unit) {
    SahihScreen(tr("Saya rasa saya ditipu", "I think I was scammed"), onBack, speakText = "$title. $speak", onSpeak = vm::speak) {
        LinearProgressIndicator(progress = { step / 5f }, modifier = Modifier.fillMaxWidth(), color = Sos)
        Text(title, style = MaterialTheme.typography.headlineSmall)
        content()
    }
}

@Composable
private fun Field(label: String, value: String, type: KeyboardType = KeyboardType.Text, minLines: Int = 1, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = onChange, label = { Text(label) }, minLines = minLines,
        modifier = Modifier.fillMaxWidth(), textStyle = MaterialTheme.typography.bodyLarge,
        keyboardOptions = KeyboardOptions(keyboardType = type),
    )
}

private val detailsSaver = androidx.compose.runtime.saveable.listSaver<ScamDetails, String>(
    save = { listOf(it.whatHappened, it.scammerNumber, it.amount, it.accountTo, it.dateTime) },
    restore = { ScamDetails(it[0], it[1], it[2], it[3], it[4]) },
)

fun detailsSummary(d: ScamDetails, lang: Lang): String {
    fun v(s: String) = s.ifBlank { "-" }
    return if (lang == Lang.MS) """
        RINGKASAN KES PENIPUAN (dari aplikasi Sahih)
        Apa yang berlaku: ${v(d.whatHappened)}
        Nombor penipu: ${v(d.scammerNumber)}
        Jumlah: RM ${v(d.amount)}
        Akaun penerima: ${v(d.accountTo)}
        Tarikh dan masa: ${v(d.dateTime)}
    """.trimIndent() else """
        SCAM CASE SUMMARY (from the Sahih app)
        What happened: ${v(d.whatHappened)}
        Scammer's number: ${v(d.scammerNumber)}
        Amount: RM ${v(d.amount)}
        Account the money went to: ${v(d.accountTo)}
        Date and time: ${v(d.dateTime)}
    """.trimIndent()
}
