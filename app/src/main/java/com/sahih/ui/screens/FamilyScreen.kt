package com.sahih.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.sahih.AppViewModel
import com.sahih.data.Actions
import com.sahih.i18n.tr
import com.sahih.ui.components.BigButton
import com.sahih.ui.components.InfoCard
import com.sahih.ui.components.SecondaryButton
import com.sahih.ui.theme.Calm
import com.sahih.ui.theme.InkMuted
import com.sahih.ui.theme.Navy
import com.sahih.ui.theme.Warn

/** Family tab: trusted contacts with one-tap call/WhatsApp, and the way into helper setup (FR01.1). */
@Composable
fun FamilyScreen(vm: AppViewModel, onSetup: () -> Unit) {
    val context = LocalContext.current
    val s = vm.settings
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(tr("Keluarga", "Family"), style = MaterialTheme.typography.displaySmall, color = Navy)
        if (s.contacts.isEmpty()) {
            InfoCard {
                Text(tr("Belum ada ahli keluarga. Minta anak, cucu atau penjaga anda sediakan Sahih.", "No family yet. Ask a child, grandchild or carer to set up Sahih."), style = MaterialTheme.typography.bodyLarge)
            }
        }
        s.contacts.forEach { c ->
            InfoCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(c.name, style = MaterialTheme.typography.titleLarge)
                        Text("${c.relationship} · ${c.phone}", style = MaterialTheme.typography.bodyMedium, color = InkMuted)
                    }
                    if (c.id == s.mainContact?.id) Icon(Icons.Filled.Star, contentDescription = tr("Utama", "Main"), tint = Warn)
                }
                BigButton(tr("Telefon", "Call"), { Actions.dial(context, c.phone) }, icon = Icons.Filled.Call, color = Calm)
                SecondaryButton("WhatsApp", { Actions.whatsApp(context, c.phone, "") }, icon = Icons.AutoMirrored.Filled.Chat)
            }
        }
        SecondaryButton(tr("Tetapan penolong", "Helper setup"), onSetup, icon = Icons.Filled.Settings)
    }
}
