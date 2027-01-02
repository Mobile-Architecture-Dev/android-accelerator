package com.androidaccelerator.p22.ch06.gauntlet.pr08

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager

/**
 * PR 8: "Pauses the music when the headphones are pulled out. We clean up in onDestroy."
 */
class PlayerActivity : Activity() {
    var pauses = 0
    private val unplugged = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) { pauses++ }
    }

    override fun onStart() {
        super.onStart()
        registerReceiver(unplugged, IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY))
    }

    override fun onStop() { // 👈 the partner of onStart
        unregisterReceiver(unplugged)
        super.onStop()
    }
}
