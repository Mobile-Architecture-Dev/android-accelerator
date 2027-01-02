package com.androidaccelerator.p22.ch06.gauntlet.pr08

import android.content.Intent
import android.media.AudioManager
import android.os.Looper
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class Pr08Test {
    @Test fun `back from another app, unplugged once, paused once`() {
        val screen = Robolectric.buildActivity(PlayerActivity::class.java).create().start().stop().start()
        screen.get().sendBroadcast(Intent(AudioManager.ACTION_AUDIO_BECOMING_NOISY))
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(1, screen.get().pauses)
    }
}
