package com.androidaccelerator.p03.ch02.bakery

import android.os.Looper
import android.widget.TextView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowTrace

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ColdStartTest {
    private fun waitUntil(condition: () -> Boolean) {
        val end = System.nanoTime() + 5_000_000_000
        while (!condition()) {
            check(System.nanoTime() < end) { "This didn't happen within 5 seconds" }
            Thread.sleep(5)
            shadowOf(Looper.getMainLooper()).idle()
        }
    }

    private fun launch() = Robolectric.buildActivity(MainActivity::class.java).setup().get()
    private fun text(activity: MainActivity): String {
        val root = activity.findViewById<android.view.ViewGroup>(android.R.id.content)
        return (root.getChildAt(0) as TextView).text.toString()
    }

    @Test fun `every piece of work has a name in the trace`() {
        ShadowTrace.setEnabled(true)
        Oven.bake("test cake", 1)
        assertTrue(ShadowTrace.getPreviousSections().any { it == "test cake" })
    }

    @Test fun `only the crash reporter keeps the main thread busy`() {
        launch()
        waitUntil { Oven.done.map { it.first }.containsAll(listOf("crash reporter", "menu", "analytics")) }
        assertEquals(listOf("crash reporter"), Oven.done.filter { it.second }.map { it.first })
    }

    @Test fun `the crash reporter comes first`() {
        launch()
        assertEquals("crash reporter", Oven.done.first().first)
    }

    @Test fun `the menu still arrives`() {
        val activity = launch()
        waitUntil { "Pretzel" in text(activity) }
    }

    @org.junit.Before fun clean() { shadowOf(Looper.getMainLooper()).idle() }
    @org.junit.After fun reset() { Oven.done.clear() }
}
