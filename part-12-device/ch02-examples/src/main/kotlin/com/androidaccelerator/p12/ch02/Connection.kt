package com.androidaccelerator.p12.ch02

import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkCapabilities.NET_CAPABILITY_CAPTIVE_PORTAL
import android.net.NetworkCapabilities.NET_CAPABILITY_NOT_METERED
import android.net.NetworkCapabilities.NET_CAPABILITY_TEMPORARILY_NOT_METERED
import android.net.NetworkCapabilities.NET_CAPABILITY_VALIDATED
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged

/** What Android knows about the network that our requests use. */
data class Connection(
    val network: Network,
    val validated: Boolean,
    val signInPage: Boolean,
    /** Costs the user money, or could. */
    val metered: Boolean,
    val blocked: Boolean = false,
)

/** Null means: no network at all. */
fun ConnectivityManager.connection(): Flow<Connection?> = callbackFlow {
    var current: Connection? = null
    fun publish(next: Connection?) { current = next; trySend(next) }

    val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) =
            publish(capabilities.toConnection(network, current))

        override fun onBlockedStatusChanged(network: Network, blocked: Boolean) =
            publish(current?.takeIf { it.network == network }?.copy(blocked = blocked))

        override fun onLost(network: Network) = publish(null)
    }
    if (activeNetwork == null) publish(null) // 👈 without a network, no callback comes at the start
    registerDefaultNetworkCallback(callback)
    awaitClose { unregisterNetworkCallback(callback) }
}.distinctUntilChanged().conflate()

private fun NetworkCapabilities.toConnection(network: Network, before: Connection?) = Connection(
    network = network,
    validated = hasCapability(NET_CAPABILITY_VALIDATED),
    signInPage = hasCapability(NET_CAPABILITY_CAPTIVE_PORTAL),
    metered = !hasCapability(NET_CAPABILITY_NOT_METERED) &&
        !hasCapability(NET_CAPABILITY_TEMPORARILY_NOT_METERED),
    blocked = before?.takeIf { it.network == network }?.blocked ?: false,
)
