package com.androidaccelerator.p11.ch04

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/** One channel for each thing that a user may want to switch off on its own. */
enum class Channel(val id: String, val title: String, val importance: Int) {
    MESSAGES("messages", "Messages from friends", NotificationManagerCompat.IMPORTANCE_HIGH),
    ORDERS("orders", "Your orders", NotificationManagerCompat.IMPORTANCE_DEFAULT),
    IDEAS("ideas", "Ideas for the weekend", NotificationManagerCompat.IMPORTANCE_LOW),
}

/** Safe to call at every start. A channel that exists keeps what the user has chosen. */
fun createChannels(context: Context) {
    val channels = Channel.entries.map { channel ->
        NotificationChannelCompat.Builder(channel.id, channel.importance).setName(channel.title).build()
    }
    NotificationManagerCompat.from(context).createNotificationChannelsCompat(channels)
}

/** Two locks: the permission for the whole app, and the switch of this one channel. */
fun canShow(context: Context, channel: Channel): Boolean {
    val allowed = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
    val manager = NotificationManagerCompat.from(context)
    val importance = manager.getNotificationChannelCompat(channel.id)?.importance
    return allowed && manager.areNotificationsEnabled() &&
        importance != NotificationManagerCompat.IMPORTANCE_NONE
}
