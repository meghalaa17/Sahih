package com.sahih.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalPolice
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.ui.graphics.vector.ImageVector
import com.sahih.engine.Bi

/** UR09 / FR09.1-FR09.2 lesson content (DR04: scam types reported in Malaysia). */
object Lessons {
    data class Question(val q: Bi, val options: List<Bi>, val correct: Int, val why: Bi)
    data class Lesson(val id: String, val icon: ImageVector, val title: Bi, val slides: List<Bi>, val quiz: List<Question>)

    private val yes = Bi("Ya", "Yes")
    private val no = Bi("Tidak", "No")

    val all = listOf(
        Lesson(
            "police", Icons.Filled.LocalPolice,
            Bi("Panggilan polis atau mahkamah palsu", "Fake police or court call"),
            listOf(
                Bi("Seseorang telefon dan kata dia dari polis, mahkamah, Bank Negara atau LHDN.", "Someone calls and says they are from the police, a court, Bank Negara or LHDN."),
                Bi("Dia kata akaun anda terlibat dengan pengubahan wang atau dadah, dan anda akan ditangkap.", "They say your account is linked to money laundering or drugs, and you will be arrested."),
                Bi("Dia minta anda pindahkan wang ke 'akaun selamat' atau beri OTP. Ini PENIPUAN.", "They ask you to move money to a 'safe account' or give an OTP. This is a SCAM."),
                Bi("Polis sebenar tidak akan sekali-kali minta wang atau OTP melalui telefon. Letak telefon dan telefon keluarga.", "Real police never ask for money or an OTP over the phone. Hang up and call family."),
            ),
            listOf(
                Question(Bi("'Polis' telefon dan minta anda pindahkan wang ke akaun selamat. Patutkah anda buat?", "The 'police' call and ask you to move money to a safe account. Should you do it?"), listOf(yes, no), 1,
                    Bi("Tidak. Tiada 'akaun selamat'. Polis tidak pernah minta pindahan wang.", "No. There is no 'safe account'. Police never ask you to transfer money.")),
                Question(Bi("Apa yang patut anda buat dahulu?", "What should you do first?"), listOf(Bi("Beri OTP supaya kes selesai", "Give the OTP so the case is closed"), Bi("Letak telefon dan telefon keluarga", "Hang up and call family")), 1,
                    Bi("Letak telefon. Kemudian telefon keluarga atau balai polis sendiri.", "Hang up. Then call family or the police station yourself.")),
                Question(Bi("Pemanggil kata panggilan ini rahsia dan jangan beritahu sesiapa. Ini tanda…", "The caller says the call is secret and you must tell no one. This is a sign of…"), listOf(Bi("Penipuan", "A scam"), Bi("Siasatan biasa", "A normal investigation")), 0,
                    Bi("Penipu mahu anda terasing. Sentiasa beritahu keluarga.", "Scammers want you alone. Always tell your family.")),
            ),
        ),
        Lesson(
            "himum", Icons.Filled.Smartphone,
            Bi("'Hi Mak' dari nombor baru di WhatsApp", "'Hi Mum' WhatsApp from a new number"),
            listOf(
                Bi("Anda terima WhatsApp: 'Hi Mak, ni nombor baru saya. Phone lama rosak.'", "You get a WhatsApp: 'Hi Mum, this is my new number. My old phone broke.'"),
                Bi("Tidak lama kemudian, dia minta wang untuk bayar sesuatu dengan segera.", "Soon after, they ask for money to pay for something urgently."),
                Bi("Sebelum bayar, telefon nombor LAMA anak anda, atau tanya soalan yang hanya anak anda tahu.", "Before paying, call your child's OLD number, or ask a question only your child would know."),
            ),
            listOf(
                Question(Bi("Nombor baru mengaku anak anda dan minta RM800. Apa langkah pertama?", "A new number says it is your child and asks for RM800. What is the first step?"), listOf(Bi("Pindahkan wang", "Transfer the money"), Bi("Telefon nombor lama anak", "Call your child's old number")), 1,
                    Bi("Sahkan dahulu melalui nombor lama atau ahli keluarga lain.", "Check first through the old number or another family member.")),
                Question(Bi("Dia kata tak boleh bercakap di telefon, hanya mesej. Ini…", "They say they cannot talk on the phone, only text. This is…"), listOf(Bi("Mencurigakan", "Suspicious"), Bi("Biasa", "Normal")), 0,
                    Bi("Penipu elak panggilan suara kerana suara mereka berbeza.", "Scammers avoid voice calls because their voice is different.")),
                Question(Bi("Boleh Sahih bantu?", "Can Sahih help?"), listOf(yes, no), 0,
                    Bi("Ya. Kongsi mesej ke Sahih, kemudian tekan Tanya keluarga.", "Yes. Share the message to Sahih, then press Ask my family.")),
            ),
        ),
        Lesson(
            "parcel", Icons.Filled.LocalShipping,
            Bi("SMS bungkusan atau saman palsu", "Fake parcel or summons SMS"),
            listOf(
                Bi("SMS kata bungkusan anda tertahan, atau anda ada saman trafik yang belum dibayar.", "An SMS says your parcel is held, or that you have an unpaid traffic fine."),
                Bi("Ia ada pautan untuk 'bayar sedikit' atau 'kemas kini alamat'.", "It has a link to 'pay a small fee' or 'update your address'."),
                Bi("Pautan itu membawa ke laman palsu yang mencuri butiran bank anda. Jangan tekan. Semak dengan Sahih.", "The link goes to a fake site that steals your bank details. Do not tap it. Check it with Sahih."),
            ),
            listOf(
                Question(Bi("SMS minta RM2 untuk hantar semula bungkusan melalui pautan. Patutkah anda bayar?", "An SMS asks for RM2 to redeliver a parcel through a link. Should you pay?"), listOf(yes, no), 1,
                    Bi("Tidak. Bayaran kecil itu untuk mencuri butiran kad anda.", "No. The small fee is a trick to steal your card details.")),
                Question(Bi("Pautan pendek seperti bit.ly dalam SMS saman adalah…", "A short link like bit.ly in a summons SMS is…"), listOf(Bi("Tanda bahaya", "A warning sign"), Bi("Pautan rasmi", "An official link")), 0,
                    Bi("Jabatan rasmi guna laman rasmi .gov.my, bukan pautan pendek.", "Official offices use official .gov.my sites, not short links.")),
                Question(Bi("Anda sudah masukkan butiran bank. Apa yang perlu dibuat?", "You already entered your bank details. What should you do?"), listOf(Bi("Tunggu dan lihat", "Wait and see"), Bi("Telefon bank dan 997 segera", "Call your bank and 997 right away")), 1,
                    Bi("Lebih cepat lebih baik. Guna butang 'Saya rasa saya ditipu'.", "The faster the better. Use the 'I think I was scammed' button.")),
            ),
        ),
    )

    fun byId(id: String) = all.firstOrNull { it.id == id }
}
