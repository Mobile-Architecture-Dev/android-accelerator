package com.androidaccelerator.p22.ch06.gauntlet.pr02

import android.app.Activity
import android.app.Application
import org.robolectric.Robolectric
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class Pr02Test {
    @Test fun `a singleton doesn't hold a screen`() {
        val screen = Robolectric.buildActivity(Activity::class.java).create().get()
        assertEquals(true, Tracker.get(screen).context is Application)
    }
}
