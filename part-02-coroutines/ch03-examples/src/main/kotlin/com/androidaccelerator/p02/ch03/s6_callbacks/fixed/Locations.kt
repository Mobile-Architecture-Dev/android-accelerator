package com.androidaccelerator.p02.ch03.s6_callbacks.fixed

import com.androidaccelerator.p02.ch03.s6_callbacks.LocationCallback
import com.androidaccelerator.p02.ch03.s6_callbacks.LocationException
import com.androidaccelerator.p02.ch03.s6_callbacks.LocationSdk
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

suspend fun LocationSdk.awaitPlace(): String = suspendCancellableCoroutine { continuation ->
    val callback = object : LocationCallback {
        override fun onLocation(place: String) {
            if (continuation.isActive) continuation.resume(place)
        }
        override fun onError(message: String) {
            if (continuation.isActive) continuation.resumeWithException(LocationException(message))
        }
    }
    continuation.invokeOnCancellation { cancel(callback) }
    request(callback)
}
