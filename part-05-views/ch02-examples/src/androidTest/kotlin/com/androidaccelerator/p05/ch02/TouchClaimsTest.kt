package com.androidaccelerator.p05.ch02

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.os.SystemClock
import android.util.Log
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.MotionEvent.ACTION_CANCEL
import android.view.MotionEvent.ACTION_DOWN
import android.view.MotionEvent.ACTION_MOVE
import android.view.MotionEvent.ACTION_UP
import android.view.VelocityTracker
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.widget.FrameLayout
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@SuppressLint("ClickableViewAccessibility")
class TouchClaimsTest {
    @get:Rule val rule = ActivityScenarioRule(HostActivity::class.java)

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val diary = Diary()
    private var downTime = 0L
    private var clock = 0L

    private fun onMain(block: () -> Unit) {
        var error: Throwable? = null
        rule.scenario.onActivity { error = runCatching(block).exceptionOrNull() }
        error?.let { throw it }
    }

    private fun show(view: View) {
        rule.scenario.onActivity { it.setContentView(view) }
        InstrumentationRegistry.getInstrumentation().waitForIdleSync()
        Thread.sleep(100)
    }

    /** One finger. Each event comes 10 ms after the last one. */
    private fun View.send(action: Int, x: Float = 100f, y: Float = 100f): Boolean {
        if (action == ACTION_DOWN) { downTime = SystemClock.uptimeMillis(); clock = downTime } else clock += 10
        val event = MotionEvent.obtain(downTime, clock, action, x, y, 0)
        return dispatchTouchEvent(event).also { event.recycle() }
    }

    private fun stage(leaf: View, inner: DiaryGroup = DiaryGroup(context, "inner", diary), outer: DiaryGroup = DiaryGroup(context, "outer", diary)): DiaryGroup {
        inner.addView(leaf)
        outer.addView(inner)
        show(outer)
        return outer
    }

    @Test fun downTheTreeAndUpAgain() {
        val root = stage(DiaryView(context, "leaf", diary, consumes = false))
        onMain { root.send(ACTION_DOWN) }
        assertEquals(
            listOf(
                "outer.dispatch DOWN", "outer.onIntercept DOWN",
                "inner.dispatch DOWN", "inner.onIntercept DOWN",
                "leaf.onTouch DOWN", "inner.onTouch DOWN", "outer.onTouch DOWN",
            ),
            diary.lines,
        )
    }

    @Test fun whoeverRefusesTheDownGetsNothingElse() {
        val root = stage(
            leaf = DiaryView(context, "leaf", diary, consumes = false),
            outer = DiaryGroup(context, "outer", diary, consumes = true),
        )
        onMain {
            root.send(ACTION_DOWN)
            diary.lines.clear()
            root.send(ACTION_MOVE)
            root.send(ACTION_UP)
        }
        assertEquals(listOf("outer.dispatch MOVE", "outer.onTouch MOVE", "outer.dispatch UP", "outer.onTouch UP"), diary.lines)
    }

    @Test fun theStolenGesture() {
        val root = stage(
            leaf = DiaryView(context, "leaf", diary),
            outer = DiaryGroup(context, "outer", diary, consumes = true, interceptIf = { it.action == ACTION_MOVE && it.y > 150 }),
        )
        onMain {
            root.send(ACTION_DOWN)
            root.send(ACTION_MOVE, y = 120f)
            diary.lines.clear()
            root.send(ACTION_MOVE, y = 200f)       // the outer one steals here
            root.send(ACTION_MOVE, y = 210f)
            root.send(ACTION_UP, y = 210f)
        }
        assertEquals(
            listOf(
                "outer.dispatch MOVE", "outer.onIntercept MOVE",
                "inner.dispatch CANCEL", "inner.onIntercept CANCEL", "leaf.onTouch CANCEL",
                "outer.dispatch MOVE", "outer.onTouch MOVE",
                "outer.dispatch UP", "outer.onTouch UP",
            ),
            diary.lines,
        )
    }

    @Test fun pleaseDoNotIntercept() {
        val steals = { e: MotionEvent -> e.action == ACTION_MOVE }
        val leaf = DiaryView(context, "leaf", diary, onEvent = { view, event ->
            if (event.action == ACTION_DOWN) view.parent.requestDisallowInterceptTouchEvent(true)
        })
        val root = stage(leaf, outer = DiaryGroup(context, "outer", diary, interceptIf = steals))
        onMain {
            root.send(ACTION_DOWN)
            root.send(ACTION_MOVE)
        }
        assertTrue("leaf.onTouch MOVE" in diary.lines)
        assertFalse("outer.onIntercept MOVE" in diary.lines)
    }

    @Test fun theWishIsForgottenWithTheNextDown() {
        val steals = { e: MotionEvent -> e.action == ACTION_MOVE }
        val root = stage(DiaryView(context, "leaf", diary), outer = DiaryGroup(context, "outer", diary, interceptIf = steals))
        onMain {
            root.requestDisallowInterceptTouchEvent(true)      // before the finger is down: useless
            root.send(ACTION_DOWN)
            root.send(ACTION_MOVE)
        }
        assertTrue("leaf.onTouch CANCEL" in diary.lines)
    }

    @Test fun aParentThatInterceptsTheDownCannotBeAsked() {
        val root = stage(DiaryView(context, "leaf", diary), outer = DiaryGroup(context, "outer", diary, interceptIf = { true }))
        onMain { root.send(ACTION_DOWN) }
        assertFalse(diary.lines.any { it.startsWith("leaf") })
    }

    @Test fun theListenerComesFirstAndCanEatTheClick() {
        var clicks = 0
        val seen = mutableListOf<Int>()
        fun button(eats: Boolean) = TextView(context).apply {
            setOnClickListener { clicks++ }
            setOnTouchListener { _, e -> seen += e.action; eats }
        }
        val polite = button(eats = false)
        val greedy = button(eats = true)
        val group = FrameLayout(context).apply { addView(polite, 300, 300); addView(greedy, FrameLayout.LayoutParams(300, 300).apply { topMargin = 400 }) }
        show(group)
        onMain { group.send(ACTION_DOWN, y = 100f); group.send(ACTION_UP, y = 100f) }
        InstrumentationRegistry.getInstrumentation().waitForIdleSync()
        assertEquals(1, clicks)
        onMain { group.send(ACTION_DOWN, y = 500f); group.send(ACTION_UP, y = 500f) }
        InstrumentationRegistry.getInstrumentation().waitForIdleSync()
        assertEquals("No click from the greedy one", 1, clicks)
    }

    @Test fun theClickComesInAMessageAfterTheUp() {
        val order = mutableListOf<String>()
        val button = TextView(context).apply { setOnClickListener { order += "click" } }
        show(button)
        onMain {
            button.send(ACTION_DOWN)
            button.send(ACTION_UP)
            order += "UP has returned"
        }
        InstrumentationRegistry.getInstrumentation().waitForIdleSync()
        assertEquals(listOf("UP has returned", "click"), order)
    }

    @Test fun aDisabledButtonStillEatsTheTouch() {
        val button = TextView(context).apply { setOnClickListener { }; isEnabled = false }
        val root = stage(button)
        onMain { assertTrue(root.send(ACTION_DOWN)) }
        assertFalse(diary.lines.any { "onTouch" in it })
    }

    @Test fun theFingerMayLeaveTheView() {
        val leaf = DiaryView(context, "leaf", diary)
        val group = FrameLayout(context).apply { addView(leaf, 200, 200) }
        show(group)
        onMain { group.send(ACTION_DOWN); group.send(ACTION_MOVE, x = 900f, y = 900f) }
        assertEquals(listOf("leaf.onTouch DOWN", "leaf.onTouch MOVE"), diary.lines)
    }

    @Test fun withoutOnDownThereIsNoScroll() {
        fun scrolls(onDown: Boolean): Int {
            var count = 0
            lateinit var detector: GestureDetector
            onMain { detector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
                override fun onDown(e: MotionEvent) = onDown
                override fun onScroll(e1: MotionEvent?, e2: MotionEvent, distanceX: Float, distanceY: Float) = true.also { count++ }
            }) }
            val view = View(context).apply { setOnTouchListener { _, e -> detector.onTouchEvent(e) } }
            val group = FrameLayout(context).apply { addView(view, MATCH_PARENT, MATCH_PARENT) }
            show(group)
            onMain {
                group.send(ACTION_DOWN)
                repeat(10) { group.send(ACTION_MOVE, y = 100f + it * 30) }
                group.send(ACTION_UP, y = 400f)
            }
            return count
        }
        assertEquals(0, scrolls(onDown = false))
        assertTrue(scrolls(onDown = true) > 5)
    }

    @Test fun slopAndVelocity() {
        val config = ViewConfiguration.get(context)
        Log.i("Ch02", "slop=${config.scaledTouchSlop}px density=${context.resources.displayMetrics.density} longPress=${ViewConfiguration.getLongPressTimeout()} minFling=${config.scaledMinimumFlingVelocity}")
        assertEquals((8 * context.resources.displayMetrics.density).toInt(), config.scaledTouchSlop)
        val tracker = VelocityTracker.obtain()
        val start = SystemClock.uptimeMillis()
        for (i in 0..10) {
            val action = if (i == 0) ACTION_DOWN else ACTION_MOVE
            MotionEvent.obtain(start, start + i * 10, action, 0f, i * 20f, 0).also { tracker.addMovement(it); it.recycle() }
        }
        tracker.computeCurrentVelocity(1000)
        assertEquals("20 px in 10 ms are 2000 px/s", 2000f, tracker.yVelocity, 50f)
        tracker.recycle()
    }

    private fun list(rows: Int) = RecyclerView(context).apply {
        layoutManager = LinearLayoutManager(context)
        adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            override fun getItemCount() = rows
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
                object : RecyclerView.ViewHolder(TextView(parent.context).apply { layoutParams = ViewGroup.LayoutParams(MATCH_PARENT, 200) }) {}
            override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) = Unit
        }
    }

    @Test fun oneGestureMovesTheHeaderAndThenTheList() {
        val list = list(100)
        val header = View(context).apply { setBackgroundColor(Color.BLUE) }
        val root = CollapsingHeader(context).apply {
            addView(header, FrameLayout.LayoutParams(MATCH_PARENT, 400))
            addView(list, FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT))
        }
        show(root)
        val steps = mutableListOf<Pair<Int, Int>>()
        onMain {
            root.send(ACTION_DOWN, y = 1500f)
            for (i in 1..12) {
                root.send(ACTION_MOVE, y = 1500f - i * 60f)
                steps += root.scrollY to list.computeVerticalScrollOffset()
            }
            root.send(ACTION_CANCEL, y = 780f)
        }
        Log.i("Ch02", "header to list: $steps")
        val (headerScroll, listScroll) = steps.last()
        assertEquals("The header is gone", 400, headerScroll)
        assertTrue("and the same finger moves the list", listScroll > 100)
        assertTrue("The list waits for the header", steps.none { it.first < 400 && it.second > 0 })
    }
}
