package com.androidaccelerator.p21.ch04

import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * The idea behind "forward secrecy", and only the idea: one step of a hash ratchet.
 * For a real app, use a reviewed library. Never this.
 */
class KeyChain(private var chainKey: ByteArray) {
    /** A new key for each message. The old chain key is overwritten, so there's no way back. */
    fun nextMessageKey(): ByteArray {
        val messageKey = hmac(chainKey, 1)
        chainKey = hmac(chainKey, 2)
        return messageKey
    }

    /** What a thief would find on the phone right now. */
    fun stolen(): KeyChain = KeyChain(chainKey.copyOf())

    private fun hmac(key: ByteArray, input: Byte): ByteArray =
        Mac.getInstance("HmacSHA256").run {
            init(SecretKeySpec(key, "HmacSHA256"))
            doFinal(byteArrayOf(input))
        }
}
