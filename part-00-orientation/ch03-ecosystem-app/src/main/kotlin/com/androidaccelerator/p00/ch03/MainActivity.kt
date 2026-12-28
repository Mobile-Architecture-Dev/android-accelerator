package com.androidaccelerator.p00.ch03

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier

/** Shows the platform version the app runs on, and posts the notification from chapter 0.3.1. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Column(Modifier.safeDrawingPadding()) {
                    Text("SDK_INT: ${Build.VERSION.SDK_INT}")
                    Button(onClick = ::notifyDelivery) { Text("Show delivery notification") }
                }
            }
        }
    }

    private fun notifyDelivery() {
        val missingPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        if (missingPermission) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 0)
            return
        }
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "Deliveries", NotificationManager.IMPORTANCE_DEFAULT),
        )
        manager.notify(1, DeliveryNotifier(this).build(CHANNEL_ID, "18:30"))
    }

    private companion object {
        const val CHANNEL_ID = "deliveries"
    }
}
