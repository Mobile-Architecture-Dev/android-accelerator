package com.androidaccelerator.p02.ch03.s6_callbacks

import java.io.IOException

interface LocationCallback {
    fun onLocation(place: String)
    fun onError(message: String)
}

/** A typical SDK with callbacks. */
interface LocationSdk {
    fun request(callback: LocationCallback)
    fun cancel(callback: LocationCallback)
}

class LocationException(message: String) : IOException(message)
