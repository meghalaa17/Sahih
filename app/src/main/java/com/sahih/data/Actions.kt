package com.sahih.data

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.widget.Toast

/**
 * Outgoing actions. Sahih only opens the dialler or the share sheet; the senior makes
 * every call and decides what to send (SR04). Nothing is sent automatically.
 */
object Actions {
    const val NSRC = "997"
    const val MCMC_ADUAN = "https://aduan.mcmc.gov.my/"
    const val SEMAK_MULE = "https://semakmule.rmp.gov.my/"

    fun dial(context: Context, number: String) {
        safeStart(context, Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + number.filter { it.isDigit() || it == '+' })))
    }

    fun openUrl(context: Context, url: String) = safeStart(context, Intent(Intent.ACTION_VIEW, Uri.parse(url)))

    /** FR06.2: share through any app the senior picks. */
    fun share(context: Context, text: String, title: String) {
        val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
        safeStart(context, Intent.createChooser(send, title))
    }

    fun sms(context: Context, phone: String, text: String) {
        safeStart(context, Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + phone.filter { it.isDigit() || it == '+' })).putExtra("sms_body", text))
    }

    /** Opens WhatsApp chat with the contact and the message ready; the senior presses send. */
    fun whatsApp(context: Context, phone: String, text: String) {
        val digits = (com.sahih.engine.LocalRiskEngine.normalizePhone(phone) ?: phone).filter(Char::isDigit)
        val uri = Uri.parse("https://wa.me/$digits?text=" + Uri.encode(text))
        safeStart(context, Intent(Intent.ACTION_VIEW, uri))
    }

    fun isOnline(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        return if (Build.VERSION.SDK_INT >= 23) {
            cm.getNetworkCapabilities(cm.activeNetwork)?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        } else {
            @Suppress("DEPRECATION") cm.activeNetworkInfo?.isConnected == true
        }
    }

    private fun safeStart(context: Context, intent: Intent) {
        try {
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, "No app found / Tiada aplikasi", Toast.LENGTH_LONG).show()
        }
    }
}
