package com.sahih.engine

/** The three result levels of FR04.8. There is deliberately no "safe" level (FR04.9, NFR13). */
enum class RiskLevel(val label: Bi) {
    LOW(Bi("Risiko rendah", "Low risk")),
    CAUTION(Bi("Berhati-hati", "Be careful")),
    HIGH(Bi("Risiko tinggi", "High risk")),
}

/** Language of a checked text (FR04.4). */
enum class TextLanguage { MALAY, ENGLISH, MIXED, UNKNOWN }

data class ExtractedIdentifiers(
    val urls: List<String> = emptyList(),
    val phones: List<String> = emptyList(),
    val accountNumbers: List<String> = emptyList(),
)

/** One plain-language reason shown on the result screen. */
data class RiskReason(val text: Bi, val points: Int)

/** Result of a Safe Browsing (or other) link check, FR04.7. */
sealed class LinkCheckOutcome {
    /** At least one link is on a phishing or malware list. */
    data class Listed(val url: String, val threat: String) : LinkCheckOutcome()
    /** All links were checked and none was listed. */
    object NotListed : LinkCheckOutcome()
    /** The check could not run (offline, no API key, error). The app says so (NFR09). */
    data class NotChecked(val why: Bi) : LinkCheckOutcome()
    /** The text had no links. */
    object NoLinks : LinkCheckOutcome()
}

data class RiskResult(
    val checkedText: String,
    val language: TextLanguage,
    val identifiers: ExtractedIdentifiers,
    val level: RiskLevel,
    val reasons: List<RiskReason>,
    val rulePoints: Int,
    /** 0..1 from the on-device model, or null when no model is available. */
    val modelScore: Float?,
    val modelIsDemo: Boolean,
    val linkCheck: LinkCheckOutcome,
) {
    /** FR04.9: a Low result always says it is not a guarantee. */
    val summary: Bi
        get() = when (level) {
            RiskLevel.HIGH -> Bi(
                "Ini nampak seperti penipuan. Jangan pindahkan wang, jangan beri OTP. Berhenti dan tanya keluarga.",
                "This looks like a scam. Do not transfer money or share your OTP. Stop and ask your family.",
            )
            RiskLevel.CAUTION -> Bi(
                "Ada tanda-tanda yang perlu disemak. Jangan buat apa-apa dahulu. Tanya keluarga atau semak melalui saluran rasmi.",
                "Some signs need a closer look. Do not act yet. Ask your family or check through an official channel.",
            )
            RiskLevel.LOW -> Bi(
                "Kami tidak jumpa tanda penipuan yang kuat. Ini BUKAN jaminan selamat.",
                "We did not find strong scam signs. This is NOT a guarantee that it is safe.",
            )
        }
}
