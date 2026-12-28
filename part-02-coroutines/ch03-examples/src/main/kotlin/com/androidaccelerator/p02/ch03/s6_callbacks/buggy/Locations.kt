package com.androidaccelerator.p02.ch03.s6_callbacks.buggy

import com.androidaccelerator.p02.ch03.s6_callbacks.LocationCallback
import com.androidaccelerator.p02.ch03.s6_callbacks.LocationSdk
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

suspend fun LocationSdk.awaitPlace(): String = suspendCoroutine { continuation ->
    request(object : LocationCallback {
        override fun onLocation(place: String) = continuation.resume(place)
        override fun onError(message: String) = Unit          // TODO: handle errors
    })
}
