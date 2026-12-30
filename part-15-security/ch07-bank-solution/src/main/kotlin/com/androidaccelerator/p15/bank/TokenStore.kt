package com.androidaccelerator.p15.bank

import android.content.Context
import android.util.Base64
import java.security.GeneralSecurityException
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec

class TokenStore(context: Context) {
    private val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)

    fun save(token: String) {
        val cipher = Cipher.getInstance(AES_GCM).apply { init(Cipher.ENCRYPT_MODE, BankKeys.token()) }
        val box = cipher.iv + cipher.doFinal(token.toByteArray())
        prefs.edit().putString("token", Base64.encodeToString(box, Base64.NO_WRAP)).apply()
    }

    /** Null means: log in again. That's also the answer if the key is gone, or if somebody changed the file. */
    fun read(): String? {
        val text = prefs.getString("token", null) ?: return null
        return try {
            val box = Base64.decode(text, Base64.NO_WRAP)
            val cipher = Cipher.getInstance(AES_GCM)
            cipher.init(Cipher.DECRYPT_MODE, BankKeys.token(), GCMParameterSpec(128, box, 0, NONCE))
            String(cipher.doFinal(box, NONCE, box.size - NONCE))
        } catch (e: GeneralSecurityException) { null } catch (e: IllegalArgumentException) { null }
    }

    private companion object { const val AES_GCM = "AES/GCM/NoPadding"; const val NONCE = 12 }
}
