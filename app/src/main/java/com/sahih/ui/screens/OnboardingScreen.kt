package com.sahih.ui.screens

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sahih.AppViewModel
import com.sahih.engine.Lang
import com.sahih.i18n.tr
import com.sahih.ui.components.BigButton
import com.sahih.ui.components.IconBadge
import com.sahih.ui.components.InfoCard
import com.sahih.ui.components.SahihScreen
import com.sahih.ui.components.SecondaryButton
import com.sahih.ui.theme.Navy

/** FR02.4: first-run screen that explains Sahih and offers helper setup. */
@Composable
fun OnboardingScreen(vm: AppViewModel, onSetup: () -> Unit, onSkip: () -> Unit) {
    val body = tr(
        "Sahih membantu anda mengelak penipuan. Semak mesej atau pautan yang mencurigakan, dapat amaran bila nombor berisiko menelefon, dan tanya keluarga dengan satu tekan. Sahih tidak menggantikan polis, bank atau NSRC 997.",
        "Sahih helps you avoid scams. Check a suspicious message or link, get a warning when a risky number calls, and ask your family in one tap. Sahih does not replace the police, your bank or NSRC 997.",
    )
    SahihScreen(title = tr("Selamat datang", "Welcome"), onBack = null, speakText = body, onSpeak = vm::speak) {
        IconBadge(Icons.Filled.VerifiedUser, Navy, size = 96)
        Text(tr("Sahih: Semak sebelum percaya", "Sahih: Check before you trust"), style = MaterialTheme.typography.headlineSmall)
        Text(body, style = MaterialTheme.typography.bodyLarge)
        InfoCard {
            Text(tr("Bahasa", "Language"), style = MaterialTheme.typography.titleMedium)
            Row {
                SecondaryButton("Bahasa Malaysia", { vm.update { it.copy(lang = Lang.MS) } }, Modifier.weight(1f))
                Spacer(Modifier.height(0.dp))
            }
            SecondaryButton("English", { vm.update { it.copy(lang = Lang.EN) } })
        }
        BigButton(tr("Penolong: sediakan sekarang", "Helper: set up now"), onSetup)
        SecondaryButton(tr("Nanti", "Later"), onSkip)
    }
}
