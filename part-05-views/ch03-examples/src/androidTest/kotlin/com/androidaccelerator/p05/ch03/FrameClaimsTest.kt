package com.androidaccelerator.p05.ch03

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import android.util.Log
import android.view.Choreographer
import android.view.Display
import android.view.FrameMetrics
import android.view.PixelCopy
import android.view.View
import android.view.ViewAnimationUtils
import android.view.Window
import android.widget.FrameLayout
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
class FrameClaimsTest {
    @get:Rule val rule = ActivityScenarioRule(HostActivity::class.java)

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun onMain(block: (HostActivity) -> Unit) = rule.scenario.onActivity { block(it) }.let { }

    private fun show(view: View) {
        onMain { it.setContentView(view) }
        settle()
    }

    private fun settle(millis: Long = 200) {
        InstrumentationRegistry.getInstrumentation().waitForIdleSync()
        Thread.sleep(millis)
    }

    private fun report(text: String) = Log.i("Ch03", text).let { }

    @Test fun animationThenTraversal() {
        val order = CopyOnWriteArrayList<String>()
        val view = DrawnView(context) { order += "onDraw" }
        show(view)
        order.clear()
        onMain {
            view.invalidate()
            Choreographer.getInstance().postFrameCallback { order += "frame callback" }
            view.postOnAnimation { order += "postOnAnimation" }
        }
        settle()
        assertEquals(listOf("frame callback", "postOnAnimation", "onDraw"), order)
    }

    @Test fun everybodyInAFrameGetsTheSameTime() {
        val times = CopyOnWriteArrayList<Long>()
        onMain {
            Choreographer.getInstance().postFrameCallback { times += it; Thread.sleep(5) }
            Choreographer.getInstance().postFrameCallback { times += it }
        }
        settle()
        assertEquals(times[0], times[1])
    }

    @Test fun theBarrierLetsTheFrameGoFirst() {
        val order = CopyOnWriteArrayList<String>()
        val view = DrawnView(context) { order += "onDraw" }
        show(view)
        order.clear()
        onMain {
            Handler(Looper.getMainLooper()).post { order += "posted before invalidate" }
            view.invalidate()                                                   // the barrier goes up here
            Handler(Looper.getMainLooper()).post { order += "posted after invalidate" }
            Handler.createAsync(Looper.getMainLooper()).post { order += "asynchronous" }
        }
        settle()
        report("barrier: $order")
        assertEquals(listOf("posted before invalidate", "asynchronous", "onDraw", "posted after invalidate"), order)
    }

    @Test fun thereIsARenderThread() {
        show(DrawnView(context))
        val names = File("/proc/self/task").listFiles()!!.map { File(it, "comm").readText().trim() }
        assertTrue(names.toString(), "RenderThread" in names)
    }

    @Test fun aBlockedMainThreadStopsViewsButNotASurfaceView() {
        val clock = SurfaceClock(context)
        val view = DrawnView(context)
        lateinit var animator: ValueAnimator
        show(FrameLayout(context).apply { addView(clock, 400, 400); addView(view, FrameLayout.LayoutParams(400, 400).apply { topMargin = 500 }) })
        onMain {
            animator = ValueAnimator.ofFloat(0f, 1f).apply { duration = 10_000; addUpdateListener { view.invalidate() }; start() }
        }
        settle(500)
        var viewDraws = -1
        var surfaceFrames = -1
        onMain {
            val before = view.draws to clock.frames
            Thread.sleep(500)
            viewDraws = view.draws - before.first
            surfaceFrames = clock.frames - before.second
            animator.cancel()
        }
        report("main blocked for 500 ms: view=$viewDraws surface=$surfaceFrames")
        assertEquals(0, viewDraws)
        assertTrue(surfaceFrames > 5)
    }

    /** A circular reveal runs on the RenderThread. So it goes on while the Main Thread sleeps. */
    @Test fun theRenderThreadAnimatesAlone() {
        val view = View(context).apply { setBackgroundColor(Color.RED); visibility = View.INVISIBLE }
        val root = FrameLayout(context).apply { setBackgroundColor(Color.WHITE); addView(view) }
        show(root)
        val worker = HandlerThread("copy").apply { start() }
        val shares = CopyOnWriteArrayList<Int>()
        lateinit var window: Window
        onMain {
            window = it.window
            view.visibility = View.VISIBLE
            ViewAnimationUtils.createCircularReveal(view, view.width / 2, view.height / 2, 0f, view.height.toFloat()).apply { duration = 1500; start() }
        }
        Thread.sleep(200)
        val blocked = CountDownLatch(1)
        Handler(Looper.getMainLooper()).post { blocked.countDown(); Thread.sleep(700) }
        blocked.await()
        repeat(4) {
            val bitmap = Bitmap.createBitmap(50, 100, Bitmap.Config.ARGB_8888)
            val done = CountDownLatch(1)
            PixelCopy.request(window, bitmap, { done.countDown() }, Handler(worker.looper))
            done.await(1, TimeUnit.SECONDS)
            var red = 0
            for (x in 0 until 50) for (y in 0 until 100) if (Color.green(bitmap.getPixel(x, y)) < 128) red++
            shares += red * 100 / 5000
            Thread.sleep(120)
        }
        worker.quit()
        report("reveal while main is blocked, share of red: $shares %")
        assertTrue(shares.toString(), shares.last() > shares.first())
    }

    private fun framesOf(view: View, count: Int = 20): List<FrameMetrics> {
        val worker = HandlerThread("metrics").apply { start() }
        val metrics = CopyOnWriteArrayList<FrameMetrics>()
        val listener = Window.OnFrameMetricsAvailableListener { _, m, _ -> metrics += FrameMetrics(m) }
        show(view)
        onMain { it.window.addOnFrameMetricsAvailableListener(listener, Handler(worker.looper)) }
        repeat(count) { onMain { view.invalidate() }; Thread.sleep(60) }
        settle()
        onMain { it.window.removeOnFrameMetricsAvailableListener(listener) }
        worker.quit()
        return metrics
    }

    private fun List<FrameMetrics>.median(id: Int) = map { it.getMetric(id) / 1_000_000.0 }.sorted().let { it[it.size / 2] }

    @Test fun frameMetricsNameThePhase() {
        val quick = framesOf(DrawnView(context))
        val slow = framesOf(DrawnView(context) { Thread.sleep(30) })
        for ((name, frames) in listOf("quick" to quick, "slow onDraw" to slow)) {
            report("$name: draw=%.1f sync=%.1f issue=%.1f total=%.1f deadline=%.1f".format(
                frames.median(FrameMetrics.DRAW_DURATION), frames.median(FrameMetrics.SYNC_DURATION),
                frames.median(FrameMetrics.COMMAND_ISSUE_DURATION), frames.median(FrameMetrics.TOTAL_DURATION),
                if (Build.VERSION.SDK_INT >= 31) frames.median(FrameMetrics.DEADLINE) else 0.0,
            ))
        }
        assertTrue(slow.median(FrameMetrics.DRAW_DURATION) >= 30)
        assertTrue(quick.median(FrameMetrics.DRAW_DURATION) < 10)
    }

    @Test fun whatTheDisplaySays() {
        lateinit var display: Display
        onMain { display = it.display!! }
        report("refresh rate=${display.refreshRate}")
        if (Build.VERSION.SDK_INT >= 36) {
            report("supported=${display.supportedRefreshRates.toList()} arr=${display.hasArrSupport()} " +
                "normal=${display.getSuggestedFrameRate(Display.FRAME_RATE_CATEGORY_NORMAL)} high=${display.getSuggestedFrameRate(Display.FRAME_RATE_CATEGORY_HIGH)}")
        }
        assertTrue(display.refreshRate > 0)
    }
}
