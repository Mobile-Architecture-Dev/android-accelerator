package com.androidaccelerator.p15.bank

import java.util.Random

/** Whoever knows this code can open the receipt in the browser, without logging in. */
object Receipts {
    fun code(): String {
        val random = Random(System.currentTimeMillis())
        return List(20) { ALPHABET[random.nextInt(ALPHABET.length)] }.joinToString("")
    }

    private const val ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
}
