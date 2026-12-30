package com.androidaccelerator.p12.ch02

import android.content.Context
import android.net.nsd.DiscoveryRequest
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.os.Build
import androidx.annotation.RequiresApi
import java.net.InetAddress
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

data class Printer(val name: String, val addresses: List<InetAddress>, val port: Int)

/** The system shows a list, and the user picks one. We only ever learn about that one. */
@RequiresApi(Build.VERSION_CODES.CINNAMON_BUN)
fun Context.pickPrinter(): Flow<Printer> = callbackFlow {
    val nsd = getSystemService(NsdManager::class.java)
    val request = DiscoveryRequest.Builder("_ipp._tcp")
        .setFlags(DiscoveryRequest.FLAG_SHOW_PICKER) // 👈 no permission needed
        .build()

    val callback = object : NsdManager.ServiceInfoCallback {
        override fun onServiceUpdated(info: NsdServiceInfo) {
            trySend(Printer(info.serviceName, info.hostAddresses, info.port))
        }
        override fun onServiceLost() = Unit
        override fun onServiceInfoCallbackRegistrationFailed(errorCode: Int) {
            close(IllegalStateException("search failed: $errorCode"))
        }
        override fun onServiceInfoCallbackUnregistered() = Unit
    }
    nsd.registerServiceInfoCallback(request, mainExecutor, callback)
    awaitClose { runCatching { nsd.unregisterServiceInfoCallback(callback) } }
}
