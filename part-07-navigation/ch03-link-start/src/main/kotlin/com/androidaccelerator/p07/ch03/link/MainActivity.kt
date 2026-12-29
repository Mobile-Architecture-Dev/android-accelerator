package com.androidaccelerator.p07.ch03.link

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

class MainActivity : ComponentActivity() {
    private val links = Channel<String>(Channel.UNLIMITED)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        deliver(intent)
        setContent { MaterialTheme { LateApp(links.receiveAsFlow(), session) } }
    }

    private fun deliver(intent: Intent) {
        intent.dataString?.let(links::trySend)
    }

    companion object { val session = Session() }
}
