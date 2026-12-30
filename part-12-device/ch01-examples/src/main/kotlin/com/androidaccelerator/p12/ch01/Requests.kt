package com.androidaccelerator.p12.ch01

import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.Priority

/** Three jobs, three requests. All numbers in milliseconds. */
object Requests {
    /** The map is open, and somebody is looking at it. */
    val map: LocationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 2_000)
        .setMinUpdateDistanceMeters(5f)
        .build()

    /** On tour, phone in the pocket: measure every 5 seconds, deliver every 30. */
    val tour: LocationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5_000)
        .setMaxUpdateDelayMillis(30_000)
        .build()

    /** Nice to have: take what others ask for, but pay nothing. */
    val passive: LocationRequest = LocationRequest.Builder(Priority.PRIORITY_PASSIVE, 10 * 60_000)
        .setMinUpdateIntervalMillis(2 * 60_000)
        .setMaxUpdateDelayMillis(60 * 60_000)
        .build()
}
