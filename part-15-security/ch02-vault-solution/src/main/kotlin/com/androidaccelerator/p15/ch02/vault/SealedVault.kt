package com.androidaccelerator.p15.ch02.vault

import java.security.GeneralSecurityException
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec

/** A box: 1 byte key number, 12 bytes nonce, then the ciphertext with a 16-byte tag at the end. */
class SealedVault(private val keys: KeyRing) : Vault {
    override fun lock(secret: String, owner: String): ByteArray {
        val number = keys.newest
        val cipher = Cipher.getInstance(AES_GCM)
        cipher.init(Cipher.ENCRYPT_MODE, keys[number]) // The provider picks a new random nonce.
        cipher.updateAAD(label(number, owner))
        return byteArrayOf(number.toByte()) + cipher.iv + cipher.doFinal(secret.toByteArray())
    }

    override fun open(box: ByteArray, owner: String): String? {
        if (box.size < HEADER + TAG_BYTES) return null
        val number = box[0].toInt()
        val key = keys[number] ?: return null
        return try {
            val cipher = Cipher.getInstance(AES_GCM)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_BYTES * 8, box, 1, NONCE_BYTES))
            cipher.updateAAD(label(number, owner))
            String(cipher.doFinal(box, HEADER, box.size - HEADER))
        } catch (e: GeneralSecurityException) {
            null // Changed, damaged, or not yours. We don't say which.
        }
    }

    override fun isOld(box: ByteArray) = box.isEmpty() || box[0].toInt() != keys.newest

    /** Isn't encrypted, but it's sealed too: a different owner breaks the seal. */
    private fun label(number: Int, owner: String) = "token|$number|$owner".toByteArray()

    private companion object {
        const val AES_GCM = "AES/GCM/NoPadding"
        const val NONCE_BYTES = 12
        const val TAG_BYTES = 16
        const val HEADER = 1 + NONCE_BYTES
    }
}
