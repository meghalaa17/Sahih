package com.sahih.ai

import com.sahih.engine.Bi
import com.sahih.engine.LinkCheckOutcome
import com.sahih.engine.LinkChecker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * FR04.7: checks links with the Google Safe Browsing API.
 *
 * This prototype uses the v4 Lookup API (threatMatches:find), which sends the full URLs.
 * TODO(D4): switch to the Update API / v5 hash-prefix search so that only hash prefixes
 *  leave the phone, as required by SR10, and add a local cache.
 * The API key comes from local.properties via BuildConfig (SR11); with no key the
 * check reports NotChecked and the on-device result is still shown (NFR09).
 */
class SafeBrowsingLinkChecker(
    private val apiKey: String,
    private val isOnline: () -> Boolean,
) : LinkChecker {

    override suspend fun check(urls: List<String>): LinkCheckOutcome {
        if (urls.isEmpty()) return LinkCheckOutcome.NoLinks
        if (apiKey.isBlank()) return LinkCheckOutcome.NotChecked(
            Bi("Semakan Google Safe Browsing belum disediakan dalam prototaip ini.", "The Google Safe Browsing check is not set up in this prototype."),
        )
        if (!isOnline()) return LinkCheckOutcome.NotChecked(
            Bi("Tiada internet, jadi pautan tidak disemak dengan Google.", "No internet, so links were not checked with Google."),
        )
        return withContext(Dispatchers.IO) {
            val body = JSONObject()
                .put("client", JSONObject().put("clientId", "sahih-fyp").put("clientVersion", "0.2"))
                .put("threatInfo", JSONObject()
                    .put("threatTypes", JSONArray(listOf("MALWARE", "SOCIAL_ENGINEERING", "UNWANTED_SOFTWARE", "POTENTIALLY_HARMFUL_APPLICATION")))
                    .put("platformTypes", JSONArray(listOf("ANY_PLATFORM")))
                    .put("threatEntryTypes", JSONArray(listOf("URL")))
                    .put("threatEntries", JSONArray(urls.map { u ->
                        JSONObject().put("url", if (u.startsWith("http")) u else "http://$u")
                    })))
            val conn = URL("https://safebrowsing.googleapis.com/v4/threatMatches:find?key=$apiKey")
                .openConnection() as HttpURLConnection
            try {
                conn.requestMethod = "POST"
                conn.connectTimeout = 4000
                conn.readTimeout = 4000
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/json")
                conn.outputStream.use { it.write(body.toString().toByteArray()) }
                if (conn.responseCode != 200) {
                    return@withContext LinkCheckOutcome.NotChecked(Bi("Semakan pautan gagal (${conn.responseCode}).", "The link check failed (${conn.responseCode})."))
                }
                val json = JSONObject(conn.inputStream.bufferedReader().readText())
                val matches = json.optJSONArray("matches")
                if (matches == null || matches.length() == 0) LinkCheckOutcome.NotListed
                else {
                    val m = matches.getJSONObject(0)
                    LinkCheckOutcome.Listed(m.getJSONObject("threat").getString("url"), m.optString("threatType"))
                }
            } catch (e: Exception) {
                LinkCheckOutcome.NotChecked(Bi("Semakan pautan gagal.", "The link check failed."))
            } finally {
                conn.disconnect()
            }
        }
    }
}
