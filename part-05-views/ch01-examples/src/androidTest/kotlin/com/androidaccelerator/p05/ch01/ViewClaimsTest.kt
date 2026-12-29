package com.androidaccelerator.p05.ch01

import android.content.Context
import android.os.Parcelable
import android.util.Log
import android.util.SparseArray
import android.view.View
import android.view.View.MeasureSpec
import android.view.View.MeasureSpec.makeMeasureSpec
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.concurrent.thread

@RunWith(AndroidJUnit4::class)
class ViewClaimsTest {
    @get:Rule val rule = ActivityScenarioRule(HostActivity::class.java)

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun <T> onActivity(block: (HostActivity) -> T): T {
        var result: Result<T>? = null
        rule.scenario.onActivity { result = runCatching { block(it) } }
        return result!!.getOrThrow()
    }

    /** Waits until the frames that are already ordered have been drawn. */
    private fun settle() {
        InstrumentationRegistry.getInstrumentation().waitForIdleSync()
        Thread.sleep(150)
        InstrumentationRegistry.getInstrumentation().waitForIdleSync()
    }

    private fun show(view: View, params: FrameLayout.LayoutParams = FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT)) {
        onActivity { it.setContentView(view, params) }
        settle()
    }

    private fun report(text: String) = Log.i("Ch01", text).let { }

    @Test fun theParentTurnsLayoutParamsIntoASpec() {
        val parents = listOf(MeasureSpec.EXACTLY, MeasureSpec.AT_MOST, MeasureSpec.UNSPECIFIED)
        val children = listOf(200, MATCH_PARENT, WRAP_CONTENT)
        val table = parents.map { p ->
            children.map { c -> CountingView.short(ViewGroup.getChildMeasureSpec(makeMeasureSpec(1000, p), 0, c)) }
        }
        assertEquals(
            listOf(
                listOf("EXACTLY 200", "EXACTLY 1000", "AT_MOST 1000"),
                listOf("EXACTLY 200", "AT_MOST 1000", "AT_MOST 1000"),
                listOf("EXACTLY 200", "UNSPECIFIED", "UNSPECIFIED"),
            ),
            table,
        )
    }

    @Test fun aPlainViewIgnoresWrapContent() {
        val view = View(context)
        view.measure(makeMeasureSpec(1000, MeasureSpec.AT_MOST), makeMeasureSpec(500, MeasureSpec.AT_MOST))
        assertEquals(1000 to 500, view.measuredWidth to view.measuredHeight)
    }

    private fun measuresOf(depth: Int, build: (Context, View, Int) -> View): Int {
        val leaf = CountingView(context)
        build(context, leaf, depth).measure(makeMeasureSpec(1080, MeasureSpec.EXACTLY), makeMeasureSpec(2000, MeasureSpec.AT_MOST))
        return leaf.measures
    }

    @Test fun nestedWeightsDoubleWithEachLevel() {
        val counts = (1..5).map { measuresOf(it, Taxation::nestedWeights) }
        report("nested weights: $counts")
        assertEquals(listOf(2, 4, 8, 16, 32), counts)
    }

    @Test fun nestedRelativeLayoutsDoubleAsWell() {
        val counts = (1..5).map { measuresOf(it, Taxation::nestedRelative) }
        report("nested RelativeLayouts: $counts")
        assertEquals(listOf(2, 4, 8, 16, 32), counts)
    }

    @Test fun oneFlatConstraintLayout() {
        val leaf = CountingView(context)
        Taxation.flat(context, leaf).measure(makeMeasureSpec(1080, MeasureSpec.EXACTLY), makeMeasureSpec(2000, MeasureSpec.AT_MOST))
        report("flat ConstraintLayout: ${leaf.measures} ${leaf.specs}")
        assertTrue(leaf.measures <= 2)
    }

    @Test fun aWrappingFrameAsksItsMatchParentChildrenTwice() {
        val a = CountingView(context, contentHeight = 40)
        val b = CountingView(context, contentHeight = 90)
        val frame = FrameLayout(context).apply {
            addView(a, FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT))
            addView(b, FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT))
        }
        frame.measure(makeMeasureSpec(1000, MeasureSpec.EXACTLY), makeMeasureSpec(500, MeasureSpec.AT_MOST))
        report("frame: ${a.specs}")
        assertEquals(listOf("EXACTLY 1000 x AT_MOST 500", "EXACTLY 1000 x EXACTLY 90"), a.specs)
    }

    @Test fun invalidateOnlyDraws() {
        val view = CountingView(context)
        show(view)
        view.reset()
        onActivity { view.invalidate() }
        settle()
        assertEquals(Triple(0, 0, 1), Triple(view.measures, view.layouts, view.draws))
    }

    @Test fun requestLayoutMeasuresAndLaysOut() {
        val view = CountingView(context)
        show(view)
        view.reset()
        onActivity { view.requestLayout() }
        settle()
        report("requestLayout: measures=${view.measures} layouts=${view.layouts} draws=${view.draws}")
        assertTrue(view.measures >= 1 && view.layouts == 1)
        assertEquals("The size is the same, so nothing is drawn", 0, view.draws)
    }

    @Test fun theNeighborIsNotMeasuredAgainWithTheSameSpec() {
        val a = CountingView(context)
        val b = CountingView(context)
        show(LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            addView(a, LinearLayout.LayoutParams(300, 100))
            addView(b, LinearLayout.LayoutParams(300, 100))
        })
        a.reset(); b.reset()
        onActivity { a.requestLayout() }
        settle()
        report("neighbor: a=${a.measures} b=${b.measures}")
        assertEquals(0, b.measures)
        assertTrue(a.measures >= 1)
    }

    @Test fun aHundredInvalidatesAreOneDraw() {
        val view = CountingView(context)
        show(view)
        view.reset()
        onActivity { repeat(100) { view.invalidate() } }
        settle()
        assertEquals(1, view.draws)
    }

    @Test fun theSizeIsKnownInAPostAfterRequestLayout() {
        val text = TextView(context)
        show(FrameLayout(context).apply { addView(text, FrameLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT)) })
        var before = -1
        var directly = -1
        var posted = -1
        onActivity {
            before = text.width
            text.text = "Hello, world!"
            directly = text.width
            text.post { posted = text.width }
        }
        settle()
        report("width: before=$before directly=$directly posted=$posted")
        assertEquals(before, directly)
        assertTrue(posted > before)
    }

    private fun fromAnotherThread(block: () -> Unit): String? {
        var error: Throwable? = null
        thread { error = runCatching(block).exceptionOrNull() }.join()
        return error?.javaClass?.simpleName
    }

    @Test fun otherThreads() {
        val view = CountingView(context)
        show(view)
        view.reset()
        val layout = fromAnotherThread { view.requestLayout() }
        val invalidate = fromAnotherThread { view.invalidate() }
        settle()
        view.reset()
        val post = fromAnotherThread { view.postInvalidate() }
        settle()
        report("from another thread: requestLayout=$layout invalidate=$invalidate postInvalidate=$post draws=${view.draws}")
        assertEquals("CalledFromWrongThreadException", layout)
        // No exception for invalidate() here, with hardware acceleration. That's luck, and not a promise.
        assertNull(post)
        assertEquals(1, view.draws)
    }

    @Test fun howOftenIsTheFirstFrameMeasured() {
        val view = CountingView(context)
        show(view)
        report("first show: measures=${view.measures} layouts=${view.layouts} draws=${view.draws} ${view.specs}")
        assertTrue(view.measures >= 1)
    }

    @Test fun stateNeedsAnId() {
        fun roundTrip(id: Int): Int {
            val state = SparseArray<Parcelable>()
            RatingView(context).apply { this.id = id; rating = 4 }.saveHierarchyState(state)
            return RatingView(context).apply { this.id = id; restoreHierarchyState(state) }.rating
        }
        assertEquals(4, roundTrip(42))
        assertEquals(0, roundTrip(View.NO_ID))
    }

    @Test fun twoViewsWithTheSameIdShareOneState() {
        fun row(first: Int, second: Int) = LinearLayout(context).apply {
            addView(RatingView(context).apply { id = 42; rating = first })
            addView(RatingView(context).apply { id = 42; rating = second })
        }
        val state = SparseArray<Parcelable>()
        row(2, 5).saveHierarchyState(state)
        val restored = row(0, 0).apply { restoreHierarchyState(state) }
        val ratings = List(2) { (restored.getChildAt(it) as RatingView).rating }
        report("same ID: $ratings")
        assertEquals(listOf(5, 5), ratings)
    }

    @Test fun ratingViewWrapsItsContent() {
        val view = RatingView(context).apply { max = 3 }
        view.measure(makeMeasureSpec(5000, MeasureSpec.AT_MOST), makeMeasureSpec(5000, MeasureSpec.AT_MOST))
        val dot = (24 * context.resources.displayMetrics.density).toInt()
        assertEquals(dot * 3, view.measuredWidth)
        assertEquals(dot, view.measuredHeight)
    }

    @Test fun invalidateAloneIsNotEnoughIfTheSizeChanges() {
        val view = RatingView(context)
        show(FrameLayout(context).apply { addView(view, FrameLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT)) })
        val before = view.width
        onActivity { view.max = 8 }
        settle()
        assertEquals(before / 5 * 8, view.width)
    }

    @Test fun translationNeitherMeasuresNorDraws() {
        val view = CountingView(context)
        show(view)
        view.reset()
        onActivity { view.translationX = 50f; view.alpha = 0.5f }
        settle()
        assertEquals(Triple(0, 0, 0), Triple(view.measures, view.layouts, view.draws))
    }
}
