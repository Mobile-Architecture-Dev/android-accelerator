package com.androidaccelerator.p15.ch02.vault

import javax.crypto.Cipher

/** "It's encrypted." It is. That's all that's good about it. */
class SealedVault(private val keys: KeyRing) : Vault {
    override fun lock(secret: String, owner: String): ByteArray =
        cipher(Cipher.ENCRYPT_MODE).doFinal(secret.toByteArray()) // TODO: the same letter always gets the same envelope

    override fun open(box: ByteArray, owner: String): String? =
        String(cipher(Cipher.DECRYPT_MODE).doFinal(box))

    override fun isOld(box: ByteArray) = false

    private fun cipher(mode: Int) = Cipher.getInstance("AES/ECB/PKCS5Padding").apply { init(mode, keys[keys.newest]) }
}
