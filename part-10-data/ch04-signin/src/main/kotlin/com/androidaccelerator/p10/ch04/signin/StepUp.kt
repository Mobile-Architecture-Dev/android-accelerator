package com.androidaccelerator.p10.ch04.signin

import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

/** "Is it still you?" before something expensive. True only after a real yes. */
suspend fun confirmItsYou(activity: FragmentActivity, title: String): Boolean = suspendCancellableCoroutine { continuation ->
    val callback = object : BiometricPrompt.AuthenticationCallback() {
        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) = continuation.resume(true)
        override fun onAuthenticationError(code: Int, message: CharSequence) = continuation.resume(false)
        // onAuthenticationFailed: one finger didn't fit. The dialog stays, so we do nothing 👈
    }
    val prompt = BiometricPrompt(activity, ContextCompat.getMainExecutor(activity), callback)
    prompt.authenticate(
        BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setAllowedAuthenticators(BIOMETRIC_STRONG or DEVICE_CREDENTIAL)
            .build(),
    )
    continuation.invokeOnCancellation { prompt.cancelAuthentication() }
}
