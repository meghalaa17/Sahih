package com.sahih.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.sahih.AlertsState
import com.sahih.AppViewModel
import com.sahih.data.Actions
import com.sahih.engine.Bi
import com.sahih.i18n.tr
import com.sahih.ui.components.IconBadge
import com.sahih.ui.components.InfoCard
import com.sahih.ui.components.SahihScreen
import com.sahih.ui.components.SecondaryButton
import com.sahih.ui.theme.InkMuted
import com.sahih.ui.theme.Warn
import com.sahih.ui.theme.WarnSoft
import java.util.Calendar

/** Built-in alert cards, shown when there is no news yet (first run, offline). */
object TipCards {
    data class Tip(val title: Bi, val body: Bi)
    val all = listOf(
        Tip(Bi("Panggilan 'polis' palsu", "Fake 'police' calls"), Bi("Penipu mengaku polis atau pegawai mahkamah dan kata akaun anda terlibat jenayah. Polis tidak akan minta anda pindahkan wang.", "Scammers say they are police or court officers and that your account is involved in a crime. Police never ask you to move money.")),
        Tip(Bi("'Hi Mak, ni nombor baru'", "'Hi Mum, this is my new number'"), Bi("Mesej dari nombor baru yang mengaku anak anda dan minta wang. Telefon nombor lama anak anda dahulu.", "A message from a new number says it is your child and asks for money. Call your child's old number first.")),
        Tip(Bi("SMS bungkusan atau saman palsu", "Fake parcel or summons SMS"), Bi("SMS kata bungkusan tertahan atau ada saman, dengan pautan. Jangan tekan pautan dan jangan beri butiran bank.", "An SMS says a parcel is held or you have a fine, with a link. Do not tap the link or give bank details.")),
        Tip(Bi("Aplikasi APK palsu", "Fake APK apps"), Bi("Penipu minta anda pasang aplikasi (.apk) untuk 'tempahan' atau 'bayaran balik'. Aplikasi ini boleh mencuri wang dari telefon anda.", "Scammers ask you to install an app (.apk) for a 'booking' or 'refund'. These apps can steal money from your phone.")),
    )
    fun forToday(): Tip = all[Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % all.size]
}

/** UR08 / FR08.1-FR08.3: one alert card at a time, with a link to the full story. */
@Composable
fun AlertsScreen(vm: AppViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    LaunchedEffect(Unit) { vm.refreshAlerts() }
    var index by rememberSaveable { mutableIntStateOf(0) }

    when (val s = vm.alerts) {
        AlertsState.Loading -> SahihScreen(tr("Amaran penipuan", "Scam alerts"), onBack) {
            CircularProgressIndicator()
        }
        is AlertsState.Ready -> {
            // News first, then the built-in tips.
            val cards: List<Triple<String, String, String?>> =
                s.items.map { Triple(it.title, "${it.source} · ${it.pubDate}", it.link) } +
                    TipCards.all.map { Triple(tr(it.title), tr(it.body), null) }
            val i = index.coerceIn(0, cards.lastIndex)
            val card = cards[i]
            SahihScreen(tr("Amaran penipuan", "Scam alerts"), onBack, speakText = card.first + ". " + card.second, onSpeak = vm::speak) {
                if (s.offline) {
                    Text(tr("Tiada internet. Ini amaran yang disimpan.", "No internet. These are saved alerts."), style = MaterialTheme.typography.bodyMedium, color = InkMuted)
                }
                Text(tr("Kad ${i + 1} daripada ${cards.size}", "Card ${i + 1} of ${cards.size}"), style = MaterialTheme.typography.labelMedium, color = InkMuted)
                InfoCard(color = WarnSoft) {
                    IconBadge(Icons.Filled.Campaign, Warn)
                    Text(card.first, style = MaterialTheme.typography.headlineSmall)
                    Text(card.second, style = MaterialTheme.typography.bodyLarge)
                    card.third?.let { link ->
                        SecondaryButton(tr("Baca berita penuh", "Read the full story"), { Actions.openUrl(context, link) }, icon = Icons.AutoMirrored.Filled.OpenInNew)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SecondaryButton(tr("Sebelum", "Previous"), { index = (i - 1).coerceAtLeast(0) }, Modifier.weight(1f), icon = Icons.AutoMirrored.Filled.ArrowBack)
                    SecondaryButton(tr("Seterusnya", "Next"), { index = (i + 1).coerceAtMost(cards.lastIndex) }, Modifier.weight(1f), icon = Icons.AutoMirrored.Filled.ArrowForward)
                }
            }
        }
    }
}
