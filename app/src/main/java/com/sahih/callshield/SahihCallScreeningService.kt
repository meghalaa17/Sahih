package com.sahih.callshield

import android.telecom.Call
import android.telecom.CallScreeningService
import com.sahih.engine.LocalRiskEngine

/**
 * UR03 Call Shield. Android passes every incoming number here before the phone rings,
 * when Sahih holds the caller ID and spam app role (FR03.1, Android 10+).
 *
 * The lookup is on the phone, against the local risky-number dataset (FR03.2, NFR07).
 * The call is ALWAYS allowed: never blocked, rejected or silenced (FR03.3).
 * A high-risk number raises the full-screen warning (FR03.4).
 */
class SahihCallScreeningService : CallScreeningService() {

    override fun onScreenCall(callDetails: Call.Details) {
        val number = callDetails.handle?.schemeSpecificPart
        val allow = CallResponse.Builder()
            .setDisallowCall(false)
            .setRejectCall(false)
            .setSkipCallLog(false)
            .setSkipNotification(false)
            .build()
        respondToCall(callDetails, allow)

        if (number != null && LocalRiskEngine.isRiskyNumber(number)) {
            CallWarningNotifier.show(this, LocalRiskEngine.normalizePhone(number) ?: number)
        }
    }
}
