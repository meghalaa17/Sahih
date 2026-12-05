package com.sahih.engine

/** FR04.4: detects the language of a text on the phone. */
fun interface LanguageDetector { suspend fun detect(text: String): TextLanguage }

/** FR04.7: checks links against phishing/malware lists. */
fun interface LinkChecker { suspend fun check(urls: List<String>): LinkCheckOutcome }

/**
 * FR04.8: combines the on-device rule engine and the link check into one level.
 *
 * - A link listed by Safe Browsing always gives High (FR04.7).
 * - Otherwise the rule-engine points and thresholds decide.
 */
class HybridRiskChecker(
    private val languageDetector: LanguageDetector,
    private val linkChecker: LinkChecker,
) {
    suspend fun check(text: String): RiskResult {
        val clean = text.trim()
        val language = runCatching { languageDetector.detect(clean) }.getOrDefault(TextLanguage.UNKNOWN)
        val rules = LocalRiskEngine.assess(clean)
        val link = if (rules.identifiers.urls.isEmpty()) LinkCheckOutcome.NoLinks
        else runCatching { linkChecker.check(rules.identifiers.urls) }
            .getOrElse { LinkCheckOutcome.NotChecked(Bi("Semakan pautan gagal.", "The link check failed.")) }
        return combine(clean, language, rules, link)
    }

    companion object {
        fun combine(
            text: String,
            language: TextLanguage,
            rules: LocalRiskEngine.RuleOutcome,
            link: LinkCheckOutcome,
        ): RiskResult {
            val reasons = rules.reasons.toMutableList()
            if (link is LinkCheckOutcome.Listed) {
                reasons.add(0, RiskReason(
                    Bi("Google Safe Browsing menyenaraikan pautan ${link.url} sebagai laman penipuan atau berbahaya.", "Google Safe Browsing lists the link ${link.url} as a scam or dangerous site."),
                    100,
                ))
            }
            val level = when {
                link is LinkCheckOutcome.Listed -> RiskLevel.HIGH
                rules.points >= LocalRiskEngine.HIGH_THRESHOLD -> RiskLevel.HIGH
                rules.points >= LocalRiskEngine.CAUTION_THRESHOLD -> RiskLevel.CAUTION
                else -> RiskLevel.LOW
            }
            return RiskResult(
                checkedText = text,
                language = language,
                identifiers = rules.identifiers,
                level = level,
                reasons = reasons.sortedByDescending { it.points },
                rulePoints = rules.points,
                linkCheck = link,
            )
        }
    }
}
