package com.sahih.ui.screens

import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.sahih.AppViewModel
import com.sahih.i18n.tr
import com.sahih.ui.components.BigButton
import com.sahih.ui.components.InfoCard
import com.sahih.ui.components.SahihScreen
import com.sahih.ui.components.SecondaryButton
import com.sahih.ui.theme.Danger
import com.sahih.ui.theme.InkMuted
import com.sahih.ui.theme.NavySoft
import com.sahih.ui.theme.WarnSoft

/** UR04 / FR04.1-FR04.2: paste, share or photograph a message, link or number. */
@Composable
fun CheckScreen(vm: AppViewModel, onBack: () -> Unit, onResult: () -> Unit) {
    val context = LocalContext.current
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp -> if (bmp != null) vm.readPhoto(bmp) }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri -> if (uri != null) vm.readPhoto(uri) }
    val help = tr(
        "Tampal mesej, pautan atau nombor telefon di dalam kotak. Atau ambil gambar mesej. Kemudian tekan Semak sekarang.",
        "Paste the message, link or phone number into the box. Or take a photo of the message. Then press Check now.",
    )

    SahihScreen(tr("Semak sesuatu", "Check something"), onBack, speakText = help, onSpeak = vm::speak) {
        Text(help, style = MaterialTheme.typography.bodyLarge)

        if (vm.fromPhoto) {
            InfoCard(color = WarnSoft) {
                Text(
                    tr("Ini teks dari gambar. Betulkan jika ada yang salah, kemudian tekan Semak sekarang.",
                        "This is the text from the photo. Fix anything that is wrong, then press Check now."),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }

        OutlinedTextField(
            value = vm.input,
            onValueChange = { vm.input = it },
            modifier = Modifier.fillMaxWidth().heightIn(min = 200.dp),
            textStyle = MaterialTheme.typography.bodyLarge,
            placeholder = { Text(tr("Tampal di sini…", "Paste here…"), style = MaterialTheme.typography.bodyLarge) },
        )

        if (vm.ocrBusy) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CircularProgressIndicator()
                Text(tr("Membaca gambar…", "Reading the photo…"), style = MaterialTheme.typography.bodyLarge)
            }
        }
        if (vm.ocrEmpty) {
            Text(
                tr("Tiada teks dijumpai. Cuba gambar yang lebih jelas.", "No text found. Please try a clearer photo."),
                style = MaterialTheme.typography.bodyLarge, color = Danger,
            )
        }

        BigButton(
            if (vm.checking) tr("Sedang menyemak…", "Checking…") else tr("Semak sekarang", "Check now"),
            { vm.runCheck { onResult() } },
            icon = Icons.Filled.Search,
            enabled = vm.input.isNotBlank() && !vm.checking,
        )

        Text(tr("Cara lain", "Other ways"), style = MaterialTheme.typography.titleMedium, color = InkMuted)
        SecondaryButton(tr("Tampal dari salinan", "Paste what I copied"), {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString()?.let { vm.input = it; vm.fromPhoto = false }
        }, icon = Icons.Filled.ContentPaste)
        SecondaryButton(tr("Ambil gambar mesej", "Take a photo of the message"), { camera.launch(null) }, icon = Icons.Filled.PhotoCamera)
        SecondaryButton(tr("Pilih gambar skrin", "Choose a screenshot"), { gallery.launch("image/*") }, icon = Icons.Filled.PhotoLibrary)

        InfoCard(color = NavySoft) {
            Text(
                tr("Anda juga boleh tekan Kongsi dalam WhatsApp atau SMS dan pilih Sahih.",
                    "You can also press Share in WhatsApp or SMS and choose Sahih."),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
