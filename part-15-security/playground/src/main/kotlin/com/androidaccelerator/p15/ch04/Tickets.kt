package com.androidaccelerator.p15.ch04

import android.content.Context
import android.util.Base64
import com.google.android.gms.tasks.Task
import com.google.android.play.core.integrity.IntegrityManagerFactory
import com.google.android.play.core.integrity.StandardIntegrityManager.PrepareIntegrityTokenRequest
import com.google.android.play.core.integrity.StandardIntegrityManager.StandardIntegrityTokenProvider
import com.google.android.play.core.integrity.StandardIntegrityManager.StandardIntegrityTokenRequest
import java.security.MessageDigest
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

/** Compiled, but not run: this needs an app on Google Play and a Google Cloud project. */
class Tickets(context: Context, private val cloudProject: Long) {
    private val manager = IntegrityManagerFactory.createStandard(context)
    private var provider: StandardIntegrityTokenProvider? = null

    /** Early, for example when the payment screen opens. It may take seconds. */
    suspend fun warmUp() {
        val request = PrepareIntegrityTokenRequest.builder().setCloudProjectNumber(cloudProject).build()
        provider = manager.prepareIntegrityToken(request).await()
    }

    /** Right before the request. The token is for exactly this body, and only our server can read it. */
    suspend fun ticketFor(body: ByteArray): String? {
        val hash = Base64.encodeToString(MessageDigest.getInstance("SHA-256").digest(body), Base64.URL_SAFE or Base64.NO_WRAP)
        val request = StandardIntegrityTokenRequest.builder().setRequestHash(hash).build()
        return provider?.request(request)?.await()?.token()
    }
}

private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { waiting ->
    addOnSuccessListener { waiting.resume(it) }
    addOnFailureListener { waiting.resumeWithException(it) }
}
