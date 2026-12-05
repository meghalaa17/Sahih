package com.sahih.ai

import android.content.Context
import android.speech.tts.TextToSpeech
import com.sahih.engine.Lang
import java.util.Locale

/**
 * FR10.1: reads results, warnings and lessons aloud with Android Text-to-Speech.
 * Uses a Malay voice when the phone has one, otherwise Indonesian (close to BM),
 * otherwise the phone's default voice.
 */
class Speaker(context: Context) : TextToSpeech.OnInitListener {
    private val tts = TextToSpeech(context.applicationContext, this)
    private var ready = false
    private var pending: Pair<String, Lang>? = null

    override fun onInit(status: Int) {
        ready = status == TextToSpeech.SUCCESS
        if (ready) {
            tts.setSpeechRate(0.85f) // a little slower for older listeners
            pending?.let { speak(it.first, it.second) }
            pending = null
        }
    }

    fun speak(text: String, lang: Lang) {
        if (!ready) { pending = text to lang; return }
        val locales = if (lang == Lang.MS) listOf(Locale("ms", "MY"), Locale("id", "ID")) else listOf(Locale("en", "MY"), Locale.UK, Locale.US)
        for (l in locales) {
            val r = tts.setLanguage(l)
            if (r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED) break
        }
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "sahih")
    }

    fun stop() { if (ready) tts.stop() }

    fun shutdown() = tts.shutdown()
}
