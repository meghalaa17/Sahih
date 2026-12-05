package com.sahih.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.os.Build
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.sahih.AppViewModel
import com.sahih.callshield.CallShieldRole
import com.sahih.data.TextSize
import com.sahih.data.TrustedContact
import com.sahih.engine.Lang
import com.sahih.i18n.tr
import com.sahih.ui.components.BigButton
import com.sahih.ui.components.InfoCard
import com.sahih.ui.components.SahihScreen
import com.sahih.ui.components.SecondaryButton
import com.sahih.ui.theme.Calm
import com.sahih.ui.theme.InkMuted
import com.sahih.ui.theme.Navy
import com.sahih.ui.theme.NavySoft
import com.sahih.ui.theme.Warn

/** UR01 / FR01.1-FR01.8: helper setup mode. */
@Composable
fun HelperSetupScreen(vm: AppViewModel, onDone: () -> Unit) {
    val context = LocalContext.current
    val s = vm.settings
    var editing by remember { mutableStateOf<TrustedContact?>(null) }
    var roleTick by remember { mutableIntStateOf(0) } // re-read role state after the system dialog

    // FR01.2: pick from the phone's contacts. ACTION_PICK on Phone.CONTENT_URI grants one-time
    // read access to the picked row, so no READ_CONTACTS permission is needed (SR03).
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        val uri = res.data?.data
        if (res.resultCode == Activity.RESULT_OK && uri != null) {
            context.contentResolver.query(
                uri,
                arrayOf(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME, ContactsContract.CommonDataKinds.Phone.NUMBER),
                null, null, null,
            )?.use { c ->
                if (c.moveToFirst()) editing = TrustedContact(name = c.getString(0) ?: "", relationship = "", phone = c.getString(1) ?: "")
            }
        }
    }
    val roleLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { roleTick++ }
    val notifPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    SahihScreen(tr("Tetapan penolong", "Helper setup"), onDone) {
        Text(
            tr("Untuk anak, cucu atau penjaga: sediakan Sahih untuk warga emas anda.", "For a child, grandchild or carer: set up Sahih for your senior."),
            style = MaterialTheme.typography.bodyLarge, color = InkMuted,
        )

        // FR01.4 language and text size
        InfoCard {
            Text(tr("Bahasa dan saiz teks", "Language and text size"), style = MaterialTheme.typography.titleMedium)
            Choice("Bahasa Malaysia", s.lang == Lang.MS) { vm.update { it.copy(lang = Lang.MS) } }
            Choice("English", s.lang == Lang.EN) { vm.update { it.copy(lang = Lang.EN) } }
            Choice(tr("Teks besar", "Large text"), s.textSize == TextSize.LARGE) { vm.update { it.copy(textSize = TextSize.LARGE) } }
            Choice(tr("Teks sangat besar", "Extra large text"), s.textSize == TextSize.EXTRA_LARGE) { vm.update { it.copy(textSize = TextSize.EXTRA_LARGE) } }
        }

        // FR01.2-FR01.3 trusted contacts
        InfoCard {
            Text(tr("Keluarga dipercayai (maksimum 5)", "Trusted family (up to 5)"), style = MaterialTheme.typography.titleMedium)
            s.contacts.forEach { c ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { vm.update { it.copy(mainContactId = c.id) } }) {
                        val main = c.id == s.mainContact?.id
                        Icon(if (main) Icons.Filled.Star else Icons.Filled.StarBorder, contentDescription = tr("Jadikan utama", "Make main contact"), tint = Warn)
                    }
                    Column(Modifier.weight(1f)) {
                        Text(c.name, style = MaterialTheme.typography.titleMedium)
                        Text("${c.relationship} · ${c.phone}", style = MaterialTheme.typography.bodyMedium, color = InkMuted)
                    }
                    IconButton(onClick = { editing = c }) { Icon(Icons.Filled.Edit, contentDescription = tr("Ubah", "Edit")) }
                    IconButton(onClick = { vm.removeContact(c.id) }) { Icon(Icons.Filled.Delete, contentDescription = tr("Buang", "Remove")) }
                }
            }
            Text(tr("Bintang = orang yang ditelefon oleh butang 'Telefon keluarga saya'.", "Star = the person called by 'Call my family'."), style = MaterialTheme.typography.bodyMedium, color = InkMuted)
            if (s.contacts.size < AppViewModel.MAX_CONTACTS) {
                SecondaryButton(tr("Tambah dengan menaip", "Add by typing"), { editing = TrustedContact(name = "", relationship = "", phone = "") }, icon = Icons.Filled.PersonAdd)
                SecondaryButton(tr("Pilih dari kenalan", "Pick from contacts"), {
                    picker.launch(Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI))
                }, icon = Icons.Filled.Contacts)
            }
        }

        // FR01.5 bank hotline
        InfoCard {
            Text(tr("Talian bank warga emas", "Senior's bank hotline"), style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = s.bankHotline, onValueChange = { v -> vm.update { it.copy(bankHotline = v) } },
                modifier = Modifier.fillMaxWidth(), textStyle = MaterialTheme.typography.bodyLarge,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                placeholder = { Text(tr("Nombor di belakang kad bank", "Number on the back of the bank card")) },
            )
        }

        // FR01.6 Call Shield
        InfoCard(color = NavySoft) {
            val on = remember(roleTick) { CallShieldRole.isHeld(context) }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Shield, contentDescription = null, tint = if (on) Calm else Navy)
                Text(
                    "  " + if (on) tr("Perisai Panggilan: HIDUP", "Call Shield: ON") else tr("Perisai Panggilan: MATI", "Call Shield: OFF"),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            Text(
                tr("Jadikan Sahih aplikasi 'ID pemanggil dan spam'. Sahih hanya memberi amaran dan tidak menyekat panggilan.",
                    "Make Sahih the 'Caller ID and spam' app. Sahih only warns and never blocks calls."),
                style = MaterialTheme.typography.bodyMedium,
            )
            if (!CallShieldRole.supported) {
                Text(tr("Perlukan Android 10 atau lebih baru.", "Needs Android 10 or newer."), style = MaterialTheme.typography.bodyMedium, color = Warn)
            } else if (!on) {
                BigButton(tr("Hidupkan Perisai Panggilan", "Turn on Call Shield"), {
                    if (Build.VERSION.SDK_INT >= 33) notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    CallShieldRole.requestIntent(context)?.let { roleLauncher.launch(it) }
                })
            }
        }

        // FR10.1 read aloud
        InfoCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(tr("Baca amaran secara automatik", "Read warnings aloud automatically"), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Switch(checked = s.readAloudAuto, onCheckedChange = { v -> vm.update { it.copy(readAloudAuto = v) } })
            }
        }

        // FR01.8 / SR08 AI explanation consent, off by default
        InfoCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(tr("Penjelasan AI (\"Terangkan lagi\")", "AI explanation (\"Explain more\")"), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Switch(checked = s.aiExplanationOn, onCheckedChange = { v -> vm.update { it.copy(aiExplanationOn = v) } })
            }
            Text(
                tr("Jika dihidupkan, apabila anda tekan 'Terangkan lagi', Sahih menghantar salinan mesej ke perkhidmatan AI dalam talian (mungkin di luar Malaysia). Nombor telefon, nombor akaun, nama, pautan dan nombor IC disembunyikan dahulu. AI hanya menerangkan; ia tidak mengubah tahap risiko dan mungkin silap. Ia mati secara asal.",
                    "If on, when you press 'Explain more', Sahih sends a copy of the message to an online AI service (possibly outside Malaysia). Phone numbers, account numbers, names, links and IC numbers are hidden first. The AI only explains; it does not change the risk level and may be wrong. It is off by default."),
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        BigButton(tr("Selesai", "Done"), onDone)
    }

    editing?.let { c -> ContactDialog(c, onDismiss = { editing = null }) { saved -> vm.upsertContact(saved); editing = null } }
}

@Composable
private fun Choice(label: String, selected: Boolean, onClick: () -> Unit) {
    if (selected) BigButton("✓  $label", onClick) else SecondaryButton(label, onClick)
}

@Composable
private fun ContactDialog(initial: TrustedContact, onDismiss: () -> Unit, onSave: (TrustedContact) -> Unit) {
    var name by remember { mutableStateOf(initial.name) }
    var rel by remember { mutableStateOf(initial.relationship) }
    var phone by remember { mutableStateOf(initial.phone) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Ahli keluarga", "Family member")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text(tr("Nama", "Name")) }, textStyle = MaterialTheme.typography.bodyLarge)
                OutlinedTextField(rel, { rel = it }, label = { Text(tr("Hubungan (cth. anak)", "Relationship (e.g. son)")) }, textStyle = MaterialTheme.typography.bodyLarge)
                OutlinedTextField(phone, { phone = it }, label = { Text(tr("Nombor telefon", "Phone number")) }, textStyle = MaterialTheme.typography.bodyLarge,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
            }
        },
        confirmButton = {
            TextButton(enabled = name.isNotBlank() && phone.isNotBlank(), onClick = {
                onSave(initial.copy(name = name.trim(), relationship = rel.trim(), phone = phone.trim()))
            }) { Text(tr("Simpan", "Save")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Batal", "Cancel")) } },
    )
}
