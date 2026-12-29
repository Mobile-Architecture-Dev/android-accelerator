package com.androidaccelerator.p05.ch01.tags

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.os.Parcelable
import android.util.SparseArray
import android.view.View
import android.view.View.MeasureSpec
import android.view.View.MeasureSpec.makeMeasureSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TagsAndRingTest {
    private val context: Context = RuntimeEnvironment.getApplication()

    private fun tag(width: Int, height: Int = 40) = View(context).apply {
        layoutParams = FlowLayout.LayoutParams(width, height)
    }

    private fun flow(vararg tags: View, gap: Int = 10) = FlowLayout(context).apply {
        this.gap = gap
        tags.forEach { addView(it) }
    }

    private fun FlowLayout.measureAndLayout(maxWidth: Int) = apply {
        measure(makeMeasureSpec(maxWidth, MeasureSpec.AT_MOST), makeMeasureSpec(2000, MeasureSpec.AT_MOST))
        layout(0, 0, measuredWidth, measuredHeight)
    }

    // Part A: FlowLayout

    @Test fun `a full row wraps to the next one`() {
        val (a, b, c) = List(3) { tag(100) }
        val flow = flow(a, b, c).measureAndLayout(maxWidth = 250)          // 100 + 10 + 100 fits, a third one doesn't
        assertEquals("The width of the longest row", 210, flow.width)
        assertEquals("Two rows and one gap", 90, flow.height)
        assertEquals(listOf(0 to 0, 110 to 0, 0 to 50), listOf(a, b, c).map { it.left to it.top })
    }

    @Test fun `the highest tag decides about the row`() {
        val (a, b, c) = listOf(tag(100, 40), tag(100, 70), tag(100, 40))
        flow(a, b, c).measureAndLayout(maxWidth = 250)
        assertEquals(80, c.top)
    }

    @Test fun `a tag that is gone takes no space, and no gap either`() {
        val (a, b, c) = List(3) { tag(100) }
        b.visibility = View.GONE
        val flow = flow(a, b, c).measureAndLayout(maxWidth = 250)
        assertEquals(40, flow.height)
        assertEquals(110, c.left)
    }

    @Test fun `margins and padding count`() {
        val a = tag(100).apply { (layoutParams as FlowLayout.LayoutParams).setMargins(5, 6, 7, 8) }
        val flow = flow(a).apply { setPadding(20, 30, 40, 50) }.measureAndLayout(maxWidth = 500)
        assertEquals(20 + 5 + 100 + 7 + 40, flow.width)
        assertEquals(30 + 6 + 40 + 8 + 50, flow.height)
        assertEquals(25 to 36, a.left to a.top)
    }

    @Test fun `without a limit, everything is one row`() {
        val flow = flow(*Array(20) { tag(100) })
        flow.measure(makeMeasureSpec(0, MeasureSpec.UNSPECIFIED), makeMeasureSpec(0, MeasureSpec.UNSPECIFIED))
        assertEquals(20 * 100 + 19 * 10, flow.measuredWidth)
        assertEquals(40, flow.measuredHeight)
    }

    // Part B: ProgressRing

    private val ringSize = (48 * context.resources.displayMetrics.density).toInt()

    @Test fun `the ring has a size of its own, and stays round`() {
        val ring = ProgressRing(context)
        ring.measure(makeMeasureSpec(1000, MeasureSpec.AT_MOST), makeMeasureSpec(600, MeasureSpec.AT_MOST))
        assertEquals(ringSize to ringSize, ring.measuredWidth to ring.measuredHeight)
        ring.measure(makeMeasureSpec(300, MeasureSpec.EXACTLY), makeMeasureSpec(600, MeasureSpec.AT_MOST))
        assertEquals(300 to 300, ring.measuredWidth to ring.measuredHeight)
    }

    private class RecordingCanvas : Canvas(Bitmap.createBitmap(200, 200, Bitmap.Config.ARGB_8888)) {
        val paints = mutableListOf<Paint>()
        val ovals = mutableListOf<RectF>()
        val sweeps = mutableListOf<Float>()

        override fun drawArc(oval: RectF, startAngle: Float, sweepAngle: Float, useCenter: Boolean, paint: Paint) {
            paints += paint
            ovals += oval
            sweeps += sweepAngle
        }
    }

    private fun drawnRing(progress: Float): Pair<ProgressRing, RecordingCanvas> {
        val ring = ProgressRing(context).apply { this.progress = progress }
        ring.measure(makeMeasureSpec(200, MeasureSpec.EXACTLY), makeMeasureSpec(200, MeasureSpec.EXACTLY))
        ring.layout(0, 0, 200, 200)
        return ring to RecordingCanvas().also { ring.draw(it) }
    }

    @Test fun `the arc shows the progress`() {
        val (_, canvas) = drawnRing(0.25f)
        assertEquals(90f, canvas.sweeps.last(), 0.01f)
    }

    @Test fun `drawing twice creates nothing new`() {
        val (ring, first) = drawnRing(0.25f)
        val second = RecordingCanvas().also { ring.draw(it) }
        assertSame("Same Paint", first.paints.last(), second.paints.last())
        assertSame("Same RectF", first.ovals.last(), second.ovals.last())
    }

    @Test fun `new progress needs a new picture, but no new layout`() {
        val (ring, _) = drawnRing(0.25f)
        assertFalse(ring.isLayoutRequested)
        ring.progress = 0.5f
        assertFalse("The size is the same", ring.isLayoutRequested)
        assertTrue("Out of range is cut off", ring.apply { progress = 7f }.progress == 1f)
    }

    @Test fun `the ring remembers its progress`() {
        val state = SparseArray<Parcelable>()
        ProgressRing(context).apply { id = 7; progress = 0.7f }.saveHierarchyState(state)
        val restored = ProgressRing(context).apply { id = 7; restoreHierarchyState(state) }
        assertEquals(0.7f, restored.progress, 0.001f)
    }
}
