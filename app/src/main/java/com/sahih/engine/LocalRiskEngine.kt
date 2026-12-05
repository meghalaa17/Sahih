package com.sahih.engine

import java.util.Locale

/**
 * On-device, rule-based risk engine (FR04.3, FR04.5, FR03.2). Deterministic and offline.
 * Thresholds kept from the earlier prototype: >= 40 points High, >= 15 Be careful.
 */
object LocalRiskEngine {
    const val HIGH_THRESHOLD = 40
    const val CAUTION_THRESHOLD = 15

    private val urlPattern = Regex("""(?:https?://|www\.)[^\s<>()"']+""", RegexOption.IGNORE_CASE)
    private val phonePattern = Regex("""(?<!\d)(?:\+?60|0)1[0-9][ -]?\d{3,4}[ -]?\d{4}(?!\d)|(?<!\d)(?:\+?60|0)[3-9][ -]?\d{3,4}[ -]?\d{4}(?!\d)""")
    private val accountPattern = Regex("""(?<!\d)\d(?:[ -]?\d){8,15}(?!\d)""")

    fun extract(text: String): ExtractedIdentifiers {
        val urls = urlPattern.findAll(text).map { it.value.trimEnd('.', ',', '!', '?', ')') }.distinct().toList()
        val phones = phonePattern.findAll(text).mapNotNull { normalizePhone(it.value) }.distinct().toList()
        val phoneDigits = phones.map { it.removePrefix("+") }.toSet() + phones.map { "0" + it.removePrefix("+60") }
        val accounts = accountPattern.findAll(text)
            .map { it.value.filter(Char::isDigit) }
            .filter { it.length in 9..16 && it !in phoneDigits }
            .distinct().toList()
        return ExtractedIdentifiers(urls, phones, accounts)
    }

    /** DR03: accepts 01X, +601X, 601X (and landlines) and returns +60 format, or null. */
    fun normalizePhone(raw: String): String? {
        var digits = raw.filter(Char::isDigit)
        if (digits.startsWith("60")) digits = digits.removePrefix("60")
        digits = digits.removePrefix("0")
        return if (digits.matches(Regex("[1-9]\\d{7,9}"))) "+60$digits" else null
    }

    fun isRiskyNumber(raw: String): Boolean = normalizePhone(raw)?.let { it in RiskRules.riskyNumbers } == true

    /** Simple keyword-based language guess, used when ML Kit Language ID is not available. */
    fun guessLanguage(text: String): TextLanguage {
        val words = text.lowercase(Locale.ROOT).split(Regex("[^a-z]+")).filter { it.isNotEmpty() }
        val ms = words.count { it in RiskRules.malayHints }
        val en = words.count { it in RiskRules.englishHints }
        return when {
            ms == 0 && en == 0 -> TextLanguage.UNKNOWN
            ms > 0 && en > 0 && minOf(ms, en) * 3 >= maxOf(ms, en) -> TextLanguage.MIXED
            ms >= en -> TextLanguage.MALAY
            else -> TextLanguage.ENGLISH
        }
    }

    data class RuleOutcome(val identifiers: ExtractedIdentifiers, val reasons: List<RiskReason>, val points: Int)

    fun assess(text: String): RuleOutcome {
        val clean = text.trim()
        val ids = extract(clean)
        val lower = " " + clean.lowercase(Locale.ROOT) + " "
        val reasons = mutableListOf<RiskReason>()

        for (g in RiskRules.groups) {
            if (g.words.any { lower.contains(it) }) reasons += RiskReason(g.reason, g.points)
        }
        ids.urls.forEach { url ->
            val u = url.lowercase(Locale.ROOT)
            when {
                RiskRules.riskyDomainParts.any { u.contains(it) } -> reasons += RiskReason(
                    Bi("Pautan $url sepadan dengan corak pautan penipuan (senarai demo).", "The link $url matches a known scam link pattern (demo list)."), 30,
                )
                RiskRules.shortenerDomains.any { u.contains(it) } -> reasons += RiskReason(
                    Bi("Pautan $url disingkatkan, jadi anda tidak nampak ke mana ia pergi.", "The link $url is shortened, so you cannot see where it goes."), 15,
                )
                u.startsWith("http://") -> reasons += RiskReason(
                    Bi("Pautan $url tidak selamat (tiada https).", "The link $url is not secure (no https)."), 10,
                )
                else -> reasons += RiskReason(
                    Bi("Ada pautan. Jangan masukkan butiran bank melalui pautan dalam mesej.", "There is a link. Never enter bank details through a link in a message."), 5,
                )
            }
        }
        ids.phones.filter { it in RiskRules.riskyNumbers }.forEach {
            reasons += RiskReason(
                Bi("Nombor $it ada dalam senarai nombor berisiko Sahih (data tempatan, bukan semakan polis).", "The number $it is in Sahih's risky-number list (local data, not a police check)."), 30,
            )
        }
        if (ids.accountNumbers.isNotEmpty() && reasons.any { it.points > 0 }) {
            reasons += RiskReason(
                Bi("Ada nombor akaun bank. Semak di Semak Mule (semakmule.rmp.gov.my) sebelum membayar.", "There is a bank account number. Check it on Semak Mule (semakmule.rmp.gov.my) before paying."), 5,
            )
        }
        return RuleOutcome(ids, reasons, reasons.sumOf { it.points })
    }
}
