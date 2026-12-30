package com.androidaccelerator.p10.ch04

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

private val base64Url = Base64.getUrlEncoder().withoutPadding()

/** Our secret for one single sign-in. It stays in the app until the very end. */
fun newVerifier(): String = base64Url.encodeToString(ByteArray(32).also { SecureRandom().nextBytes(it) })

/** What we show at the beginning. Nobody can calculate back from it to the verifier. */
fun challengeOf(verifier: String): String =
    base64Url.encodeToString(MessageDigest.getInstance("SHA-256").digest(verifier.encodeToByteArray()))
