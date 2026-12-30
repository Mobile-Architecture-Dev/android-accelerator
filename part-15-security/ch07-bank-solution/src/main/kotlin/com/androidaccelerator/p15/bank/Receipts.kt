package com.androidaccelerator.p15.bank

import java.security.SecureRandom

/** Whoever knows this code can open the receipt in the browser, without logging in. */
object Receipts {
    private val random = SecureRandom() // Never give it a seed. It finds a better one.

    fun code(): String = List(20) { ALPHABET[random.nextInt(ALPHABET.length)] }.joinToString("")

    private const val ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
}
