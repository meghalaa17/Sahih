package com.sahih.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.Sos
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sahih.AppViewModel
import com.sahih.AlertsState
import com.sahih.i18n.tr
import com.sahih.ui.components.BigButton
import com.sahih.ui.components.InfoCard
import com.sahih.ui.theme.InkMuted
import com.sahih.ui.theme.Navy
import com.sahih.ui.theme.Sos
import com.sahih.ui.theme.StopBlue
import com.sahih.ui.theme.WarnSoft

/** UR02 / FR02.1, FR02.3: exactly three big buttons and today's scam alert card. */
@Composable
fun HomeScreen(vm: AppViewModel, go: (String) -> Unit) {
    val title = tr("Apa yang anda perlukan?", "What do you need?")
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Sahih", style = MaterialTheme.typography.displaySmall, color = Navy)
                Text(title, style = MaterialTheme.typography.titleMedium, color = InkMuted)
            }
            val speak = tr(
                "Tiga butang: Semak sesuatu. Ada orang telefon saya. Saya rasa saya ditipu.",
                "Three buttons: Check something. Someone is calling me. I think I was scammed.",
            )
            IconButton(onClick = { vm.speak(speak) }, modifier = Modifier.size(64.dp)) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = tr("Dengar", "Listen"), modifier = Modifier.size(36.dp), tint = Navy)
            }
        }

        BigButton(tr("Semak sesuatu", "Check something"), { vm.newCheck(); go("check") }, icon = Icons.Filled.TravelExplore, tall = true)
        BigButton(tr("Ada orang telefon saya", "Someone is calling me"), { go("calling") }, icon = Icons.Filled.PhoneInTalk, color = StopBlue, tall = true)
        BigButton(tr("Saya rasa saya ditipu", "I think I was scammed"), { go("scammed") }, icon = Icons.Filled.Sos, color = Sos, tall = true)

        TodayAlertCard(vm) { go("alerts") }
    }
}

@Composable
private fun TodayAlertCard(vm: AppViewModel, onOpen: () -> Unit) {
    val items = (vm.alerts as? AlertsState.Ready)?.items.orEmpty()
    val tip = TipCards.forToday()
    InfoCard(Modifier.clickable(onClick = onOpen), color = WarnSoft) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Campaign, contentDescription = null, modifier = Modifier.size(30.dp))
            Spacer(Modifier.width(10.dp))
            Text(tr("Amaran penipuan hari ini", "Today's scam alert"), style = MaterialTheme.typography.titleMedium)
        }
        if (items.isNotEmpty()) {
            Text(items.first().title, style = MaterialTheme.typography.bodyLarge)
            Text(items.first().source, style = MaterialTheme.typography.bodyMedium, color = InkMuted)
        } else {
            Text(tr(tip.title), style = MaterialTheme.typography.bodyLarge)
        }
        Text(tr("Tekan untuk lihat lagi", "Tap to see more"), style = MaterialTheme.typography.labelMedium, color = Navy)
    }
}
