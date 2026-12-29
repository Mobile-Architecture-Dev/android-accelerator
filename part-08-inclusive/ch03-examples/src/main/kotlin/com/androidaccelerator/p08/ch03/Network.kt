package com.androidaccelerator.p08.ch03

import android.content.Context
import android.net.ConnectivityManager
import android.net.ConnectivityManager.RESTRICT_BACKGROUND_STATUS_ENABLED

data class NetworkFacts(val metered: Boolean, val dataSaver: Boolean, val downKbps: Int)

fun Context.networkFacts(): NetworkFacts {
    val manager = getSystemService(ConnectivityManager::class.java)
    return NetworkFacts(
        metered = manager.isActiveNetworkMetered,
        dataSaver = manager.restrictBackgroundStatus == RESTRICT_BACKGROUND_STATUS_ENABLED,
        downKbps = manager.getNetworkCapabilities(manager.activeNetwork)?.linkDownstreamBandwidthKbps ?: 0,
    )
}

/** How careful we are with somebody else's money. */
enum class DataUse { Free, Careful, Minimal }

fun NetworkFacts.dataUse(): DataUse = when {
    dataSaver -> DataUse.Minimal // the user has asked for it. No discussion
    metered || downKbps < 1_000 -> DataUse.Careful
    else -> DataUse.Free
}
