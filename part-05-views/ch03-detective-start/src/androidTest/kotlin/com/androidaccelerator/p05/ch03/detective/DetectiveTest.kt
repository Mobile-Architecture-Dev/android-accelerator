package com.androidaccelerator.p05.ch03.detective

import android.app.Activity
import android.content.Intent
import android.os.Handler
import android.os.HandlerThread
import android.util.Log
import android.view.FrameMetrics
import android.view.Window
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CopyOnWriteArrayList

@RunWith(AndroidJUnit4::class)
class DetectiveTest {

    private class Medians(frames: List<FrameMetrics>) {
        private val all = frames
        private fun of(id: Int) = all.map { it.getMetric(id) / 1_000_000.0 }.sorted().let { it[it.size / 2] }
        val late = of(FrameMetrics.UNKNOWN_DELAY_DURATION)
        val draw = of(FrameMetrics.DRAW_DURATION)
        val render = of(FrameMetrics.SYNC_DURATION) + of(FrameMetrics.COMMAND_ISSUE_DURATION)
        override fun toString() = "late=%.1f draw=%.1f render=%.1f (%d frames)".format(late, draw, render, all.size)
    }

    /** Two seconds of frames, measured by the system. */
    private fun measure(case: String): Medians {
        val worker = HandlerThread("metrics").apply { start() }
        val frames = CopyOnWriteArrayList<FrameMetrics>()
        val listener = Window.OnFrameMetricsAvailableListener { _, m, _ -> frames += FrameMetrics(m) }
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val intent = Intent(instrumentation.targetContext, CaseActivity::class.java)
            .putExtra("case", case)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        // Not with ActivityScenario: it waits until the Main Thread is idle, and here, that never happens.
        instrumentation.targetContext.startActivity(intent)
        Thread.sleep(2000)
        lateinit var activity: Activity
        instrumentation.runOnMainSync {
            activity = ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED).first()
            activity.window.addOnFrameMetricsAvailableListener(listener, Handler(worker.looper))
        }
        Thread.sleep(2000)
        instrumentation.runOnMainSync { activity.finish() }
        worker.quit()
        return Medians(frames).also { Log.i("Detective", "case $case: $it") }
    }

    @Test fun caseA_isSolved() {
        assertEquals(Suspect.MAIN_THREAD_IN_THE_FRAME.name, Report.caseA?.name)
    }

    @Test fun caseB_isSolved() {
        assertEquals(Suspect.RENDER_THREAD.name, Report.caseB?.name)
    }

    @Test fun caseC_isSolved() {
        assertEquals(Suspect.MAIN_THREAD_BEFORE_THE_FRAME.name, Report.caseC?.name)
    }

    @Test fun caseA_drawsQuickly() {
        val m = measure("A")
        assertTrue("$m", m.draw < 10)
    }

    @Test fun caseB_rendersQuickly() {
        val m = measure("B")
        assertTrue("$m", m.render < 20)
    }

    @Test fun caseC_startsOnTime() {
        val m = measure("C")
        assertTrue("$m", m.late < 16)
    }
}
