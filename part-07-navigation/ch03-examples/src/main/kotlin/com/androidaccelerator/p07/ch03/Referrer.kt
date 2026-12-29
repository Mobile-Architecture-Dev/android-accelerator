package com.androidaccelerator.p07.ch03

import android.content.Context
import android.net.Uri
import android.os.RemoteException
import androidx.core.net.toUri
import com.android.installreferrer.api.InstallReferrerClient
import com.android.installreferrer.api.InstallReferrerClient.InstallReferrerResponse
import com.android.installreferrer.api.InstallReferrerStateListener
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

/** What the Play Store kept for us, for example `utm_source=mail&link=https%3A%2F%2Fpizza…`. */
suspend fun installReferrer(context: Context): String? = suspendCancellableCoroutine { cont ->
    val client = InstallReferrerClient.newBuilder(context).build()
    client.startConnection(object : InstallReferrerStateListener {
        override fun onInstallReferrerSetupFinished(responseCode: Int) {
            val referrer = try {
                if (responseCode == InstallReferrerResponse.OK) client.installReferrer.installReferrer else null
            } catch (_: RemoteException) {
                null
            }
            client.endConnection()
            if (cont.isActive) cont.resume(referrer)
        }

        override fun onInstallReferrerServiceDisconnected() {
            if (cont.isActive) cont.resume(null)
        }
    })
}

/** Takes the link out of the referrer. It has to pass the same checks as any other link. */
fun linkFromReferrer(referrer: String): Uri? =
    "https://x/?$referrer".toUri().getQueryParameter("link")?.toUri()
