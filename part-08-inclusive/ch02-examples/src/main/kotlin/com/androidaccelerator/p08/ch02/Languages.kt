package com.androidaccelerator.p08.ch02

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

/** On Android 13 and up, this is the same setting as in the system settings. An empty list means: like the phone. */
fun useLanguage(tag: String?) =
    AppCompatDelegate.setApplicationLocales(if (tag == null) LocaleListCompat.getEmptyLocaleList() else LocaleListCompat.forLanguageTags(tag))

fun currentLanguage(): String? = AppCompatDelegate.getApplicationLocales()[0]?.toLanguageTag()
