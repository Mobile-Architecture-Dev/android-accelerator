package com.androidaccelerator.p00.ch03

import android.app.Notification
import android.content.Context
import android.os.Build

/** ✅ Checks for API 36.1 before calling a method that 36.0 doesn't have. See chapter 0.3.1. */
class DeliveryNotifier(private val context: Context) {
    fun build(channelId: String, eta: String): Notification {
        val builder = Notification.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_delivery)
            .setContentTitle("Your order is on its way")
            .setContentText("Arrives at $eta")
            .setOngoing(true)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA &&
            Build.VERSION.SDK_INT_FULL >= Build.VERSION_CODES_FULL.BAKLAVA_1   // 👈 36.1
        ) {
            builder.setRequestPromotedOngoing(true)
        }
        return builder.build()
    }
}
