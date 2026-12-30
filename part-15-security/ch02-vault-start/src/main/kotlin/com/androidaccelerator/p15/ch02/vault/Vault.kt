package com.androidaccelerator.p15.ch02.vault

import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

/** Something that was written down, for one owner. */
interface Vault {
    fun lock(secret: String, owner: String): ByteArray

    /** Null: this can't be opened (any more). Never a guess, and never a crash. */
    fun open(box: ByteArray, owner: String): String?

    /** Was this box locked with an old key? Then lock it again. */
    fun isOld(box: ByteArray): Boolean
}

/** All keys that we still know, by number. On a phone, they'd live in the Android Keystore. */
class KeyRing {
    private val keys = sortedMapOf<Int, SecretKey>()
    val newest: Int get() = keys.lastKey()

    init { rotate() }

    fun rotate() { keys[(keys.keys.maxOrNull() ?: 0) + 1] = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey() }
    fun forget(number: Int) { keys.remove(number) }
    operator fun get(number: Int): SecretKey? = keys[number]
}
