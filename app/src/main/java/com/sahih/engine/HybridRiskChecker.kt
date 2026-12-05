package com.sahih.engine

import kotlin.math.roundToInt

/** FR04.4: detects the language of a text on the phone. */
fun interface LanguageDetector { suspend fun detect(text: String): TextLanguage }

/** FR04.6: on-device scam classifier returning 0..1, or null when it cannot run. */
interface ScamClassifier {
    /** True when this is the placeholder model, not a trained TFLite model. Shown in the UI. */
    val isDemo: Boolean
    suspend fun score(text: String): Float?
}

/** FR04.7: checks links against phishing/malware lists. */
fun interface LinkChecker { suspend fun check(urls: List<String>): LinkCheckOutcome }

/**
 * FR04.8: combines rule points, the model score and the link check into one level.
 *
 * - A link listed by Safe Browsing always gives High (FR04.7).
 * - Otherwise total = rule points + model score x [MODEL_WEIGHT], with the rule-engine thresholds.
 * The LLM is never part of this (FR04.12).
 */
class HybridRiskChecker(
    private val languageDetector: LanguageDetector,
    private val classifier: ScamClassifier,
    private val linkChecker: LinkChecker,
) {
    suspend fun check(text: String): RiskResult {
        val clean = text.trim()
        val language = runCatching { languageDetector.detect(clean) }.getOrDefault(TextLanguage.UNKNOWN)
        val rules = LocalRiskEngine.assess(clean)
        val score = runCatching { classifier.score(clean) }.getOrNull()?.coerceIn(0f, 1f)
        val link = if (rules.identifiers.urls.isEmpty()) LinkCheckOutcome.NoLinks
        else runCatching { linkChecker.check(rules.identifiers.urls) }
            .getOrElse { LinkCheckOutcome.NotChecked(Bi("Semakan pautan gagal.", "The link check failed.")) }
        return combine(clean, language, rules, score, classifier.isDemo, link)
    }

    companion object {
        const val MODEL_WEIGHT = 30

        fun combine(
            text: String,
            language: TextLanguage,
            rules: LocalRiskEngine.RuleOutcome,
            modelScore: Float?,
            modelIsDemo: Boolean,
            link: LinkCheckOutcome,
        ): RiskResult {
            val reasons = rules.reasons.toMutableList()
            val modelPoints = modelScore?.let { (it * MODEL_WEIGHT).roundToInt() } ?: 0
            if (modelScore != null && modelScore >= 0.5f) {
                val pct = (modelScore * 100).roundToInt()
                reasons += RiskReason(
                    Bi("Model pintar dalam telefon menilai mesej ini $pct% serupa dengan mesej penipuan.", "The smart model on your phone rates this message $pct% similar to scam messages."),
                    modelPoints,
                )
            }
            if (link is LinkCheckOutcome.Listed) {
                reasons.add(0, RiskReason(
                    Bi("Google Safe Browsing menyenaraikan pautan ${link.url} sebagai laman penipuan atau berbahaya.", "Google Safe Browsing lists the link ${link.url} as a scam or dangerous site."),
                    100,
                ))
            }
            val total = rules.points + modelPoints
            val level = when {
                link is LinkCheckOutcome.Listed -> RiskLevel.HIGH
                total >= LocalRiskEngine.HIGH_THRESHOLD -> RiskLevel.HIGH
                total >= LocalRiskEngine.CAUTION_THRESHOLD -> RiskLevel.CAUTION
                else -> RiskLevel.LOW
            }
            return RiskResult(
                checkedText = text,
                language = language,
                identifiers = rules.identifiers,
                level = level,
                reasons = reasons.sortedByDescending { it.points },
                rulePoints = rules.points,
                modelScore = modelScore,
                modelIsDemo = modelIsDemo,
                linkCheck = link,
            )
        }
    }
}

/**
 * Placeholder classifier used until a trained TFLite model is added to assets.
 * A tiny hand-weighted logistic model over a few word features. Clearly marked as demo.
 */
class DemoScamClassifier : ScamClassifier {
    override val isDemo = true
    private val weights = mapOf(
        "otp" to 2.2, "tac" to 2.0, "polis" to 1.4, "police" to 1.4, "transfer" to 1.2, "pindahkan" to 1.2,
        "segera" to 1.0, "urgent" to 1.0, "akaun" to 0.6, "account" to 0.6, "tahniah" to 1.0, "menang" to 1.0,
        "won" to 0.9, "klik" to 0.8, "click" to 0.8, "link" to 0.5, "pautan" to 0.5, "mak" to 0.4, "baru" to 0.4,
        "new" to 0.3, "parcel" to 0.8, "saman" to 1.0, "waran" to 1.4, "bank" to 0.6, "hadiah" to 1.0,
        "terima" to -0.4, "kasih" to -0.6, "thanks" to -0.6, "makan" to -0.8, "jumpa" to -0.6, "esok" to -0.4,
    )

    override suspend fun score(text: String): Float? {
        if (text.isBlank()) return null
        val words = text.lowercase().split(Regex("[^a-z0-9]+")).filter { it.isNotEmpty() }.toSet()
        val z = -2.5 + words.sumOf { weights[it] ?: 0.0 } + if (text.contains("http")) 0.8 else 0.0
        return (1.0 / (1.0 + Math.exp(-z))).toFloat()
    }
}
