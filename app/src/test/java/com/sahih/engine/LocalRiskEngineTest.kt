package com.sahih.engine

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalRiskEngineTest {

    private val noModel = object : ScamClassifier {
        override val isDemo = false
        override suspend fun score(text: String): Float? = null
    }
    private fun checker(link: LinkCheckOutcome = LinkCheckOutcome.NotListed, model: ScamClassifier = noModel) =
        HybridRiskChecker({ LocalRiskEngine.guessLanguage(it) }, model, { link })

    @Test fun normalisesMalaysianNumbers() {
        assertEquals("+60123456789", LocalRiskEngine.normalizePhone("012-345 6789"))
        assertEquals("+60123456789", LocalRiskEngine.normalizePhone("+6012 3456789"))
        assertEquals("+60123456789", LocalRiskEngine.normalizePhone("60123456789"))
        assertNull(LocalRiskEngine.normalizePhone("12345"))
    }

    @Test fun flagsRiskyDemoNumber() {
        assertTrue(LocalRiskEngine.isRiskyNumber("011-2345 6789"))
        assertFalse(LocalRiskEngine.isRiskyNumber("019-111 2222"))
    }

    @Test fun fakePoliceMessageIsHigh() = runBlocking {
        val r = checker().check("Ini Inspektor Ali dari PDRM. Akaun anda terlibat kes pengubahan wang. Sila pindahkan wang ke akaun selamat segera dan beri kod OTP.")
        assertEquals(RiskLevel.HIGH, r.level)
        assertEquals(TextLanguage.MALAY, r.language)
    }

    @Test fun englishOtpMessageIsHigh() = runBlocking {
        val r = checker().check("Your bank account will be blocked. Reply with the OTP code immediately to verify now.")
        assertEquals(RiskLevel.HIGH, r.level)
    }

    @Test fun normalChatIsLowAndNeverSafe() = runBlocking {
        val r = checker().check("Mak, esok kita makan tengah hari di rumah Kak Long ya. Terima kasih.")
        assertEquals(RiskLevel.LOW, r.level)
        assertTrue(r.summary.en.contains("NOT a guarantee"))
    }

    @Test fun safeBrowsingHitForcesHigh() = runBlocking {
        val r = checker(LinkCheckOutcome.Listed("https://example.com", "SOCIAL_ENGINEERING")).check("See https://example.com")
        assertEquals(RiskLevel.HIGH, r.level)
    }

    @Test fun modelScoreRaisesLevel() = runBlocking {
        val model = object : ScamClassifier {
            override val isDemo = false
            override suspend fun score(text: String) = 0.95f
        }
        val r = checker(model = model).check("Hai mak, ni nombor baru saya.")
        assertEquals(RiskLevel.HIGH, r.level)
    }

    @Test fun masksPersonalData() {
        val masked = TextMasker.mask(
            "Encik Ahmad bin Ali, call 012-345 6789, IC 650101-10-5555, pay to 1234 5678 9012 at https://bit.ly/x",
        )
        assertFalse(masked.contains("Ahmad"))
        assertFalse(masked.contains("6789"))
        assertFalse(masked.contains("650101"))
        assertFalse(masked.contains("9012"))
        assertFalse(masked.contains("bit.ly"))
        assertTrue(masked.contains("[PHONE]"))
        assertTrue(masked.contains("[IC]"))
        assertTrue(masked.contains("[LINK]"))
    }
}
