package com.androidaccelerator.p13.ch03

import android.Manifest.permission.POST_NOTIFICATIONS
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay

class TeaActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var reminded by remember { mutableStateOf(false) }
            val ask = rememberLauncherForActivityResult(RequestPermission()) { allowed ->
                if (allowed) { remind(); reminded = true }
            }
            TeaScreen(kettle = { delay(2_000) }, reminded, onRemind = { ask.launch(POST_NOTIFICATIONS) })
        }
    }

    @SuppressLint("NotificationPermission") // only called when it's allowed
    private fun remind() {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel("tea", "Tea", NotificationManager.IMPORTANCE_DEFAULT))
        val note = Notification.Builder(this, "tea")
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("Don't forget your tea")
            .build()
        manager.notify(1, note)
    }
}
