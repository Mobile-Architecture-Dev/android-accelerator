package com.androidaccelerator.p05.ch05

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Path
import android.graphics.PathMeasure
import android.transition.ChangeBounds
import android.transition.TransitionManager
import android.util.Log
import android.view.View
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.view.animation.LinearInterpolator
import android.view.animation.PathInterpolator
import android.widget.FrameLayout
import androidx.constraintlayout.motion.widget.MotionLayout
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CopyOnWriteArrayList

@RunWith(AndroidJUnit4::class)
class MotionClaimsTest {
    @get:Rule val rule = ActivityScenarioRule(GalleryActivity::class.java)

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext

    private class Counting(context: Context) : View(context) {
        @Volatile var layouts = 0
        @Volatile var draws = 0
        override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) { layouts++ }
        override fun onDraw(canvas: Canvas) { draws++ }
        fun reset() { layouts = 0; draws = 0 }
    }

    private fun onMain(block: () -> Unit) {
        var error: Throwable? = null
        rule.scenario.onActivity { error = runCatching(block).exceptionOrNull() }
        error?.let { throw it }
    }

    private fun show(view: View, width: Int = 200, height: Int = 200): FrameLayout {
        val parent = FrameLayout(context).apply { addView(view, width, height) }
        rule.scenario.onActivity { it.setContentView(parent) }
        Thread.sleep(200)
        return parent
    }

    private fun report(text: String) = Log.i("Ch05", text).let { }

    @Test fun movingIsCheapAndResizingIsNot() {
        val view = Counting(context)
        show(view)
        view.reset()
        onMain { view.animate().translationX(300f).setDuration(300).start() }
        Thread.sleep(500)
        val moved = view.layouts to view.draws
        view.reset()
        onMain {
            ValueAnimator.ofInt(200, 500).apply {
                duration = 300
                addUpdateListener { view.layoutParams = view.layoutParams.apply { width = it.animatedValue as Int } }
                start()
            }
        }
        Thread.sleep(500)
        report("translationX: layouts=${moved.first} draws=${moved.second}; width: layouts=${view.layouts} draws=${view.draws}")
        assertEquals(0 to 0, moved)
        assertTrue(view.layouts > 5)
    }

    @Test fun cancelIsAlsoAnEnd() {
        val calls = CopyOnWriteArrayList<String>()
        onMain {
            val animator = ValueAnimator.ofFloat(0f, 1f).apply {
                duration = 1000
                addListener(object : AnimatorListenerAdapter() {
                    override fun onAnimationCancel(animation: Animator) { calls += "cancel" }
                    override fun onAnimationEnd(animation: Animator) { calls += "end" }
                })
                start()
            }
            animator.cancel()
        }
        assertEquals(listOf("cancel", "end"), calls)
    }

    @Test fun theEndActionDoesNotRunAfterACancel() {
        val calls = CopyOnWriteArrayList<String>()
        val view = Counting(context)
        show(view)
        onMain { view.animate().alpha(0f).setDuration(200).withEndAction { calls += "first" } }
        Thread.sleep(50)
        onMain { view.animate().cancel() }
        Thread.sleep(300)
        assertEquals(emptyList<String>(), calls)
    }

    @Test fun anEndlessAnimatorDoesNotCareAboutItsView() {
        val view = Counting(context)
        val parent = show(view)
        var updates = 0
        lateinit var animator: ValueAnimator
        onMain {
            animator = ValueAnimator.ofFloat(0f, 1f).apply {
                duration = 200
                repeatCount = ValueAnimator.INFINITE
                addUpdateListener { view.alpha = it.animatedValue as Float; updates++ }
                start()
            }
        }
        Thread.sleep(100)
        onMain { parent.removeView(view); updates = 0 }
        Thread.sleep(400)
        report("updates after the view is gone: $updates")
        onMain { animator.cancel() }
        assertTrue(updates > 5)
    }

    @Test fun halfOfTheTimeIsNotHalfOfTheWay() {
        val at = mapOf(
            "linear" to LinearInterpolator(), "accelerate" to AccelerateInterpolator(),
            "decelerate" to DecelerateInterpolator(), "fast out, slow in" to PathInterpolator(0.4f, 0f, 0.2f, 1f),
        ).mapValues { "%.2f".format(it.value.getInterpolation(0.5f)) }
        report("after half of the time: $at")
        assertEquals("0.50", at["linear"])
        assertEquals("0.25", at["accelerate"])
        assertEquals("0.75", at["decelerate"])
    }

    @Test fun aTransitionFillsInTheWay() {
        val view = Counting(context)
        val parent = show(view)
        onMain {
            TransitionManager.beginDelayedTransition(parent, ChangeBounds().setDuration(600))
            view.layoutParams = view.layoutParams.apply { width = 800 }
        }
        Thread.sleep(250)
        var middle = 0
        onMain { middle = view.width }
        Thread.sleep(700)
        report("width: 200, then $middle, then ${view.width}")
        assertTrue(middle in 201..799)
        assertEquals(800, view.width)
    }

    @Test fun motionLayoutKnowsEveryPlaceInBetween() {
        lateinit var motion: MotionLayout
        rule.scenario.onActivity {
            it.setContentView(R.layout.player)
            motion = it.findViewById(R.id.motion)
        }
        Thread.sleep(200)
        val cover = motion.findViewById<View>(R.id.cover)
        val widths = listOf(0f, 0.5f, 1f).map { progress ->
            onMain { motion.progress = progress }
            Thread.sleep(100)
            cover.width
        }
        report("MotionLayout widths: $widths")
        assertEquals(listOf(100, 300, 500), widths)
    }

    @Test fun thePhotoFlies() {
        PhotoActivity.flights.clear()
        rule.scenario.onActivity { it.thumbnail.performClick() }
        Thread.sleep(1500)
        report("shared elements: ${PhotoActivity.flights} from ${PhotoActivity.startSizes} to ${PhotoActivity.endSizes}")
        assertTrue("photo-7" in PhotoActivity.flights)
        assertEquals("It starts as small as the thumbnail", 200, PhotoActivity.startSizes.first())
        assertTrue(PhotoActivity.endSizes.first() > 200)
    }

    @Test fun theOrderOfAMatrixMatters() {
        fun Matrix.move(x: Float, y: Float) = floatArrayOf(x, y).also { mapPoints(it) }.map { Math.round(it) }
        val scaleThenMove = Matrix().apply { setScale(2f, 2f); postTranslate(100f, 0f) }
        val moveThenScale = Matrix().apply { setScale(2f, 2f); preTranslate(100f, 0f) }
        assertEquals(listOf(120, 20), scaleThenMove.move(10f, 10f))
        assertEquals(listOf(220, 20), moveThenScale.move(10f, 10f))

        // And back: where on the picture has the finger landed?
        val inverse = Matrix().also { scaleThenMove.invert(it) }
        assertEquals(listOf(10, 10), inverse.move(120f, 20f))
    }

    @Test fun halfOfAPath() {
        val path = Path().apply { moveTo(0f, 0f); lineTo(100f, 0f); lineTo(100f, 100f) }
        val measure = PathMeasure(path, false)
        assertEquals(200f, measure.length, 0.01f)
        val half = Path()
        measure.getSegment(0f, 100f, half, true)
        assertEquals(100f, PathMeasure(half, false).length, 0.01f)
    }

    @Test fun theSparklineDrawsALineAndAGradient() {
        val view = SparklineView(context).apply { values = listOf(0.5f, 0.5f) }
        onMain {
            view.measure(View.MeasureSpec.makeMeasureSpec(100, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(200, View.MeasureSpec.EXACTLY))
            view.layout(0, 0, 100, 200)
        }
        val bitmap = Bitmap.createBitmap(100, 200, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val alphas = listOf(50, 100, 120, 190).map { Color.alpha(bitmap.getPixel(50, it)) }
        report("sparkline, alpha from top to bottom: $alphas")
        assertEquals("Nothing above the line", 0, alphas[0])
        assertEquals("The line itself", 255, alphas[1])
        assertTrue("The gradient fades", alphas[2] > alphas[3] && alphas[3] > 0)
    }
}
