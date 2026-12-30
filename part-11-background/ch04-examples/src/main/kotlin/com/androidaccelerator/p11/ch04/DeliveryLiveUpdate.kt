package com.androidaccelerator.p11.ch04

import android.app.Notification
import android.content.Context
import android.graphics.Color
import androidx.core.app.NotificationCompat
import androidx.core.graphics.drawable.IconCompat

/** A delivery has a start, an end, and a user who looks at it again and again. */
data class Delivery(val restaurant: String, val minutesLeft: Int, val percent: Int)

fun deliveryNotification(context: Context, delivery: Delivery): Notification {
    val style = NotificationCompat.ProgressStyle()
        .setProgress(delivery.percent)
        .setProgressTrackerIcon(IconCompat.createWithResource(context, R.drawable.ic_scooter))
        // Segments are the parts of the way: cooking 40, riding 60. Together they make 100.
        .addProgressSegment(NotificationCompat.ProgressStyle.Segment(40).setColor(Color.rgb(230, 140, 20)))
        .addProgressSegment(NotificationCompat.ProgressStyle.Segment(60).setColor(Color.rgb(30, 130, 80)))
        .addProgressPoint(NotificationCompat.ProgressStyle.Point(40))

    return NotificationCompat.Builder(context, Channel.ORDERS.id)
        .setSmallIcon(R.drawable.ic_scooter)
        .setContentTitle("${delivery.restaurant} is on the way")
        .setContentText("About ${delivery.minutesLeft} minutes")
        .setStyle(style)
        .setOngoing(true)
        .setRequestPromotedOngoing(true) // "please make this one a Live Update"
        .setShortCriticalText("${delivery.minutesLeft} min") // the text in the status bar chip
        .setOnlyAlertOnce(true)
        .build()
}
