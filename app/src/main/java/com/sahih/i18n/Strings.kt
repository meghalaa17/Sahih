package com.sahih.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import com.sahih.engine.Bi
import com.sahih.engine.Lang

/** Current app language (FR10.2). Bahasa Malaysia is the default (DR07). */
val LocalLang = compositionLocalOf { Lang.MS }

/** Picks the Bahasa Malaysia or English text for the current language. */
@Composable
fun tr(ms: String, en: String): String = if (LocalLang.current == Lang.MS) ms else en

@Composable
fun tr(bi: Bi): String = bi.get(LocalLang.current)
