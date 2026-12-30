package com.androidaccelerator.p10.ch04.signin

import android.app.Activity
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetPasswordOption
import androidx.credentials.GetPublicKeyCredentialOption
import androidx.credentials.PasswordCredential
import androidx.credentials.PublicKeyCredential
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

/** What the backend has to check. The app itself decides nothing. */
sealed interface Proof {
    data class Passkey(val responseJson: String) : Proof
    data class Password(val id: String, val password: String) : Proof
    data class Google(val idToken: String) : Proof
}

sealed interface SignInResult {
    data class Success(val proof: Proof) : SignInResult
    data object Dismissed : SignInResult
    data object NothingSaved : SignInResult
}

/** [passkeyRequestJson] and [nonce] come from the backend, fresh for each attempt. */
suspend fun signIn(activity: Activity, passkeyRequestJson: String, webClientId: String, nonce: String): SignInResult {
    val request = GetCredentialRequest(
        listOf(
            GetPublicKeyCredentialOption(passkeyRequestJson),
            GetPasswordOption(),
            GetGoogleIdOption.Builder().setServerClientId(webClientId).setNonce(nonce).build(),
        ),
    )
    return try {
        when (val credential = CredentialManager.create(activity).getCredential(activity, request).credential) { // 👈 one sheet for all three
            is PublicKeyCredential -> SignInResult.Success(Proof.Passkey(credential.authenticationResponseJson))
            is PasswordCredential -> SignInResult.Success(Proof.Password(credential.id, credential.password))
            is CustomCredential -> SignInResult.Success(Proof.Google(GoogleIdTokenCredential.createFrom(credential.data).idToken))
            else -> SignInResult.NothingSaved
        }
    } catch (e: GetCredentialCancellationException) {
        SignInResult.Dismissed    // a decision, and not an error
    } catch (e: NoCredentialException) {
        SignInResult.NothingSaved // show the form
    }
}
