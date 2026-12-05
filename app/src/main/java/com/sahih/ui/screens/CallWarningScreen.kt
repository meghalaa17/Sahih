package com.sahih.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dangerous
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import com.sahih.AppViewModel
import com.sahih.data.Actions
import com.sahih.i18n.tr
import com.sahih.ui.components.BigButton
import com.sahih.ui.theme.Calm
import com.sahih.ui.theme.Danger

/** FR03.4, FR03.6, FR03.7: full-screen Call Shield warning for a high-risk number. */
@Composable
fun CallWarningScreen(vm: AppViewModel, number: String, onStopThink: () -> Unit, onClose: () -> Unit, onNoContact: () -> Unit) {
    val context = LocalContext.current
    val headline = tr("Amaran: nombor berisiko", "Warning: risky number")
    val message = tr(
        "Jangan sekali-kali beri OTP anda atau pindahkan wang kepada 'polis'.",
        "Never share your OTP or transfer money to the 'police'.",
    )
    LaunchedEffect(number) { if (vm.settings.readAloudAuto) vm.speak("$headline. $message") }

    Column(
        Modifier.fillMaxSize().background(Danger).verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Icon(Icons.Filled.Dangerous, contentDescription = null, tint = Color.White, modifier = Modifier.size(88.dp))
        Text(headline, style = MaterialTheme.typography.displaySmall, color = Color.White)
        Text(number, style = MaterialTheme.typography.headlineSmall, color = Color.White)
        Text(message, style = MaterialTheme.typography.headlineSmall, color = Color.White)
        Text(
            tr("Nombor ini ada dalam senarai nombor berisiko Sahih (data tempatan, bukan semakan polis atau bank).",
                "This number is in Sahih's risky-number list (local data, not a police or bank lookup)."),
            style = MaterialTheme.typography.bodyLarge, color = Color.White,
        )
        val main = vm.settings.mainContact
        BigButton(
            if (main != null) tr("Telefon ${main.name}", "Call ${main.name}") else tr("Telefon keluarga saya", "Call my family"),
            { if (main != null) Actions.dial(context, main.phone) else onNoContact() },
            icon = Icons.Filled.Call, color = Calm, tall = true,
        )
        BigButton(tr("Berhenti dan fikir", "Stop and Think"), onStopThink, icon = Icons.Filled.PanTool, color = Color.White, contentColor = Danger)
        BigButton(tr("Dengar amaran", "Hear the warning"), { vm.speak("$headline. $message") }, icon = Icons.AutoMirrored.Filled.VolumeUp, color = Color.White, contentColor = Danger)
        BigButton(tr("Tutup", "Close"), onClose, icon = Icons.Filled.Close, color = Color(0xFF7F1D1D))
    }
}
