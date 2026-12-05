package com.sahih.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.sahih.AppViewModel
import com.sahih.data.Actions
import com.sahih.i18n.tr
import com.sahih.ui.components.BigButton
import com.sahih.ui.components.RuleRow
import com.sahih.ui.theme.Calm
import com.sahih.ui.theme.StopBlue

/** UR05 / FR05.1-FR05.3: calm full-screen reminder with only two actions. */
@Composable
fun StopThinkScreen(vm: AppViewModel, onHome: () -> Unit, onNoContact: () -> Unit) {
    val context = LocalContext.current
    val r1 = tr("Jangan pindahkan wang.", "Do not transfer money.")
    val r2 = tr("Jangan beri OTP anda.", "Do not share your OTP.")
    val r3 = tr("Letak telefon dan telefon keluarga.", "Hang up and call family.")
    val title = tr("Berhenti dan fikir", "Stop and Think")
    val speech = "$title. 1. $r1 2. $r2 3. $r3"
    LaunchedEffect(Unit) { if (vm.settings.readAloudAuto) vm.speak(speech) }

    Column(
        Modifier.fillMaxSize().background(StopBlue).verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Text(title, style = MaterialTheme.typography.displaySmall, color = Color.White)
        Text(tr("Tarik nafas. Anda tidak perlu buat apa-apa sekarang.", "Take a breath. You do not need to do anything right now."), style = MaterialTheme.typography.titleMedium, color = Color.White)
        RuleRow(1, r1, color = Color(0xFFB3261E), textColor = Color.White)
        RuleRow(2, r2, color = Color(0xFFB3261E), textColor = Color.White)
        RuleRow(3, r3, color = Calm, textColor = Color.White)
        val main = vm.settings.mainContact
        BigButton(
            if (main != null) tr("Telefon ${main.name}", "Call ${main.name}") else tr("Telefon keluarga saya", "Call my family"),
            { if (main != null) Actions.dial(context, main.phone) else onNoContact() },
            icon = Icons.Filled.Call, color = Calm, tall = true,
        )
        BigButton(tr("Kembali ke utama", "Back to home"), onHome, icon = Icons.Filled.Home, color = Color.White, contentColor = StopBlue)
    }
}
