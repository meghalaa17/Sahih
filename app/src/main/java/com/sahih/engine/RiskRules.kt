package com.sahih.engine

/**
 * Keyword lists, risky-link patterns and the local risky-number dataset (FR04.5, DR04, DR05).
 *
 * Kept apart from screen code so they can be updated on their own (NFR12).
 * All numbers and domains below are DEMO data for the prototype. They are not
 * PDRM, Semak Mule, SSM or bank data (FR03.7, NFR13).
 */
object RiskRules {

    class KeywordGroup(val id: String, val points: Int, val words: List<String>, val reason: Bi)

    val groups: List<KeywordGroup> = listOf(
        KeywordGroup(
            "authority", 20,
            listOf(
                "polis", "pdrm", "police", "mahkamah", "court", "waran", "warrant", "tangkap", "arrest",
                "bnm", "bank negara", "lhdn", "kastam", "customs", "sprm", "macc", "inspektor", "inspector",
                "pegawai", "officer", "jabatan", "saman", "summons",
            ),
            Bi(
                "Mesej ini menyebut polis, mahkamah, bank atau jabatan kerajaan. Penipu selalu menyamar sebagai pihak berkuasa.",
                "It mentions the police, a court, a bank or a government office. Scammers often pretend to be officials.",
            ),
        ),
        KeywordGroup(
            "urgency", 10,
            listOf(
                "segera", "sekarang juga", "hari ini juga", "dalam masa 24 jam", "akan ditutup", "dibekukan",
                "disekat", "tindakan undang-undang", "urgent", "immediately", "right now", "within 24 hours",
                "will be blocked", "suspended", "frozen", "last chance", "peluang terakhir", "verify now",
            ),
            Bi(
                "Ia mendesak anda bertindak cepat atau mengugut. Penipu mahu anda panik.",
                "It pushes you to act fast or makes threats. Scammers want you to panic.",
            ),
        ),
        KeywordGroup(
            "otp", 30,
            listOf("otp", "tac", "kod pengesahan", "verification code", "kod 6 digit", "6-digit code", "pin anda", "your pin", "kata laluan", "password"),
            Bi(
                "Ia meminta OTP, TAC, PIN atau kata laluan. Bank dan polis tidak akan sekali-kali meminta ini.",
                "It asks for an OTP, TAC, PIN or password. Banks and police will never ask for these.",
            ),
        ),
        KeywordGroup(
            "transfer", 15,
            listOf(
                "pindahkan", "pindah wang", "transfer", "bank in", "masukkan wang", "akaun selamat", "safe account",
                "duitnow", "bayar dahulu", "pay first", "deposit", "yuran", "fee", "cukai", "tax",
            ),
            Bi(
                "Ia meminta anda memindahkan atau membayar wang.",
                "It asks you to transfer or pay money.",
            ),
        ),
        KeywordGroup(
            "prize", 10,
            listOf("tahniah", "anda menang", "hadiah", "congratulations", "you won", "you have won", "prize", "cabutan bertuah", "lucky draw", "percuma", "free gift"),
            Bi(
                "Ia menjanjikan hadiah atau wang percuma. Jika terlalu bagus untuk jadi kenyataan, ia mungkin penipuan.",
                "It promises a prize or free money. If it sounds too good to be true, it may be a scam.",
            ),
        ),
        KeywordGroup(
            "family", 15,
            listOf("hi mum", "hi mak", "hai mak", "hi ma", "hi dad", "hai ayah", "nombor baru", "new number", "ni nombor baru", "this is my new number", "phone rosak", "phone broke"),
            Bi(
                "Seseorang mengaku ahli keluarga dari nombor baru. Telefon nombor lama mereka dahulu untuk sahkan.",
                "Someone says they are family from a new number. Call their old number first to check.",
            ),
        ),
        KeywordGroup(
            "parcel", 10,
            listOf("parcel", "bungkusan", "pos laju", "poslaju", "delivery failed", "penghantaran gagal", "alamat tidak lengkap", "incomplete address"),
            Bi(
                "Ia tentang bungkusan atau penghantaran. Mesej bungkusan palsu biasa digunakan untuk mencuri maklumat.",
                "It is about a parcel or delivery. Fake parcel messages are often used to steal details.",
            ),
        ),
        KeywordGroup(
            "app", 20,
            listOf(".apk", "download app", "muat turun aplikasi", "install", "pasang aplikasi", "anydesk", "teamviewer"),
            Bi(
                "Ia meminta anda memasang aplikasi. Aplikasi palsu boleh mencuri wang dari telefon anda.",
                "It asks you to install an app. Fake apps can steal money from your phone.",
            ),
        ),
    )

    /** Parts of domains used in simulated scam links (demo list). */
    val riskyDomainParts = listOf(
        "secure-verify", "claim-reward", "maybank-secure", "maybank2u-login", "pdrm-semak", "lhdn-refund",
        "poslaju-redelivery", "butikcantikmurah", "bnm-verify",
    )

    val shortenerDomains = listOf("bit.ly", "tinyurl.com", "t.ly", "s.id", "rb.gy", "cutt.ly", "shorturl.at")

    /** Demo risky-number dataset, normalised to +60 (FR03.2, DR03, DR05). */
    val riskyNumbers = setOf(
        "+601123456789", "+60138894432", "+60123334444", "+60176667777", "+60389990000",
    )

    val malayHints = listOf(
        "anda", "saya", "akaun", "tidak", "dengan", "untuk", "sila", "segera", "wang", "kami", "ini", "yang",
        "dan", "telah", "akan", "boleh", "mak", "ayah", "tolong",
    )
    val englishHints = listOf(
        "you", "your", "the", "account", "please", "with", "for", "this", "have", "will", "now", "and",
        "is", "are", "we", "mum", "dad", "help",
    )
}
