package com.androidaccelerator.p08.ch02

import android.content.res.Resources
import android.icu.text.MessageFormat
import androidx.core.text.BidiFormatter

/** ❌ English grammar, written in Kotlin. No translator will ever see it. */
fun lettersGlued(count: Int) = "$count letter" + if (count == 1) "" else "s"

/** ✅ Every language brings its own forms, and Android picks the right one. */
fun Resources.letters(count: Int): String = getQuantityString(R.plurals.letters, count, count)

/** Two decisions in one sentence: who, and how many. That's too much for `plurals`, but not for ICU. */
fun Resources.shared(who: String, count: Int): String =
    MessageFormat(getString(R.string.shared), configuration.locales[0]).format(mapOf("who" to who, "count" to count))

/** A phone number inside a right-to-left sentence. Without the wrapping, its parts change places. */
fun Resources.call(number: String): String =
    getString(R.string.call, BidiFormatter.getInstance(configuration.locales[0]).unicodeWrap(number))
