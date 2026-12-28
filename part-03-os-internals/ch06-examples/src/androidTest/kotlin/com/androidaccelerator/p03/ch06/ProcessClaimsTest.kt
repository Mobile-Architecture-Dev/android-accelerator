package com.androidaccelerator.p03.ch06

import android.app.ActivityManager
import android.app.ApplicationExitInfo
import android.app.ApplicationExitInfo.*
import android.content.ComponentCallbacks2.*
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProcessClaimsTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context: Context = instrumentation.targetContext
    private val manager = context.getSystemService(ActivityManager::class.java)
    private fun say(text: String) { Log.i("CLAIM", text) }

    private fun victims() = manager.getHistoricalProcessExitReasons(null, 0, 0).filter { it.processName.endsWith(":victim") }

    private fun causeOfDeath(order: String): ApplicationExitInfo {
        val before = victims().size
        context.startService(Intent(context, VictimService::class.java).setAction(order))
        repeat(100) { Thread.sleep(100); if (victims().size > before) return victims().first() }
        throw AssertionError("$order: nobody died")
    }

    @Test fun every_death_has_a_reason() {
        // A service can only be started from the foreground.
        val activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        say("with an activity on the screen: ${oomScoreAdj()}")
        val seen = listOf("exception", "native", "exit", "kill").associateWith { order ->
            causeOfDeath(order).also { say("$order: reason ${it.reason}, status ${it.status}, importance ${it.importance}, ${it.description}, trace ${it.traceInputStream != null}") }.reason
        }
        activity.finish()
        assertEquals(mapOf("exception" to REASON_CRASH, "native" to REASON_CRASH_NATIVE, "exit" to REASON_EXIT_SELF, "kill" to REASON_SIGNALED), seen)
    }

    @Test fun the_cache_shrinks_in_two_steps() {
        val cache = PictureCache(maxKb = 1_000); repeat(12) { cache.put("$it", ByteArray(100 * 1024)) }
        assertEquals(1_000, cache.sizeKb())
        cache.onTrimMemory(TRIM_MEMORY_UI_HIDDEN); assertTrue(cache.sizeKb() in 1..250)
        cache.onTrimMemory(TRIM_MEMORY_BACKGROUND); assertEquals(0, cache.sizeKb())
    }

    @Test fun memory_classes() = say("memoryClass ${manager.memoryClass} MB, large ${manager.largeMemoryClass} MB, low RAM ${manager.isLowRamDevice}, LMK reports ${ActivityManager.isLowMemoryKillReportSupported()}")
}
