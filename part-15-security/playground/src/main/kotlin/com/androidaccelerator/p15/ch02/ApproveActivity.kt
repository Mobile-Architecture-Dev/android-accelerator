package com.androidaccelerator.p15.ch02

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import java.security.GeneralSecurityException
import java.security.Signature

class ApproveActivity : FragmentActivity() {
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        status = TextView(this).apply { text = "nothing signed yet"; textSize = 20f }
        val without = Button(this).apply { text = "Sign without asking"; setOnClickListener { signWithoutAsking() } }
        val with = Button(this).apply { text = "Approve"; setOnClickListener { approve("pay|CH93|4200") } }
        setContentView(LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(40, 200, 40, 40); addView(status); addView(without); addView(with) })
    }

    /** What an attacker inside our process would try: skip the dialog. */
    private fun signWithoutAsking() = show(try {
        Signature.getInstance("SHA256withECDSA").run { initSign(Keys.approval()); update("pay".toByteArray()); sign() }
        "signed, without asking anybody"
    } catch (e: GeneralSecurityException) { "refused: ${e.message?.substringBefore(" (internal")}" })

    private fun approve(transfer: String) {
        val signature = Signature.getInstance("SHA256withECDSA").apply { initSign(Keys.approval()) }
        val prompt = BiometricPrompt(this, ContextCompat.getMainExecutor(this), object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                // Not "the callback came, so it's fine". Only this signature proves something, and the server checks it.
                val signed = result.cryptoObject!!.signature!!.run { update(transfer.toByteArray()); sign() }
                show("signed: ${signed.size} bytes, valid: ${serverAccepts(transfer, signed)}, for another amount: ${serverAccepts("pay|CH93|990000", signed)}")
            }
            override fun onAuthenticationError(code: Int, message: CharSequence) = show("error $code: $message")
        })
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Send 42.00 francs to CH93?")
            .setAllowedAuthenticators(BIOMETRIC_STRONG or DEVICE_CREDENTIAL)
            .build()
        prompt.authenticate(info, BiometricPrompt.CryptoObject(signature))
    }

    private fun serverAccepts(transfer: String, signed: ByteArray) =
        Signature.getInstance("SHA256withECDSA").run { initVerify(Keys.publicKey()); update(transfer.toByteArray()); verify(signed) }

    private fun show(text: String) { status.text = text; Log.i("P15", text) }
}
