package com.sahih.engine

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalRiskEngineTest {

    private fun checker(link: LinkCheckOutcome = LinkCheckOutcome.NotListed) =
        HybridRiskChecker({ LocalRiskEngine.guessLanguage(it) }, { link })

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

    @Test fun hiMumMessageNeedsCare() = runBlocking {
        val r = checker().check("Hai mak, ni nombor baru saya. Phone rosak.")
        assertEquals(RiskLevel.CAUTION, r.level)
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

    @Test fun linkNotCheckedStillGivesRuleResult() = runBlocking {
        val r = checker(LinkCheckOutcome.NotChecked(Bi("x", "x"))).check("Tahniah anda menang hadiah! Klik https://bit.ly/abc segera")
        assertEquals(RiskLevel.CAUTION, r.level)
    }
}
