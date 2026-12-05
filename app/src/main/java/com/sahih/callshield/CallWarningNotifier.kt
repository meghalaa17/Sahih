package com.sahih.callshield

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.sahih.MainActivity
import com.sahih.R

/**
 * Shows the Call Shield warning (FR03.4). Android does not let a screening service open
 * an activity from the background, so the warning is a high-priority notification with a
 * full-screen intent that opens Sahih's warning screen over the incoming call.
 */
object CallWarningNotifier {
    private const val CHANNEL = "call_shield"
    const val EXTRA_WARNING_NUMBER = "com.sahih.WARNING_NUMBER"

    fun show(context: Context, number: String) {
        val nm = context.getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL, "Call Shield / Perisai Panggilan", NotificationManager.IMPORTANCE_HIGH),
            )
        }
        val open = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .putExtra(EXTRA_WARNING_NUMBER, number)
        val pi = PendingIntent.getActivity(context, 1, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val n = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Amaran Sahih: nombor berisiko / Risky number")
            .setContentText("Jangan beri OTP atau pindahkan wang. Never share your OTP or transfer money.")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setFullScreenIntent(pi, true)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()
        runCatching { NotificationManagerCompat.from(context).notify(42, n) } // no-op without notification permission
    }
}
