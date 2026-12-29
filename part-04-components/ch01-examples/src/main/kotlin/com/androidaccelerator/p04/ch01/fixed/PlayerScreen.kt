package com.androidaccelerator.p04.ch01.fixed

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.androidaccelerator.p04.ch01.Player

/** Plays while the screen is visible. Each step up has its step down. */
class PlaysWhileVisible(private val player: Player) : DefaultLifecycleObserver {
    override fun onStart(owner: LifecycleOwner) = player.play()
    override fun onStop(owner: LifecycleOwner) = player.pause()
    override fun onDestroy(owner: LifecycleOwner) = player.release()
}

class PlayerScreen : ComponentActivity() {
    val player = Player()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycle.addObserver(PlaysWhileVisible(player))
    }
}
