package com.sahih.engine

/** App languages (DR07: Bahasa Malaysia is the default). */
enum class Lang(val code: String) { MS("ms"), EN("en") }

/** A bilingual string. Every user-facing text in the engine carries both languages (FR10.2). */
data class Bi(val ms: String, val en: String) {
    fun get(lang: Lang): String = if (lang == Lang.MS) ms else en
}
