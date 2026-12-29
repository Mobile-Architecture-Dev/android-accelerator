package com.androidaccelerator.p04.ch01.buggy

import android.os.Bundle
import androidx.activity.ComponentActivity
import com.androidaccelerator.p04.ch01.Player

class PlayerScreen : ComponentActivity() {
    val player = Player()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        player.play()
    }

    override fun onPause() {
        super.onPause()
        player.pause()
    }

    override fun onDestroy() {
        player.release()
        super.onDestroy()
    }
}
