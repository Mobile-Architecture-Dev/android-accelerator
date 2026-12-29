package com.androidaccelerator.p07.ch03

import android.content.Intent
import android.net.Uri
import androidx.core.content.IntentSanitizer
import androidx.core.net.toUri

/** Looks right, and lets `https://pizza.example.com.evil.org` in. */
fun isOursNaive(url: String) = url.startsWith("https://pizza.example.com")

/** Compares whole parts, not the beginning of a text. */
fun isOurs(url: String): Boolean {
    val uri: Uri = url.toUri()
    return uri.scheme == "https" && uri.host == "pizza.example.com" && uri.userInfo == null
}

/** For the rare case that an intent has to be passed on: only what's on the list gets through. */
fun forwardable(untrusted: Intent, ownPackage: String): Intent =
    IntentSanitizer.Builder()
        .allowComponentWithPackage(ownPackage)
        .allowAction(Intent.ACTION_VIEW)
        .allowDataWithAuthority("pizza.example.com")
        .build()
        .sanitizeByThrowing(untrusted)
