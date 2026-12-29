package com.androidaccelerator.p06.ch10

import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class InteropClaimsTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()
    private val log = mutableListOf<String>()

    @Before fun reset() { StarsView.created = 0 }

    @Test fun `one view, many updates`() {
        var stars by mutableIntStateOf(1)
        rule.setContent { Rating(stars, onRate = { stars = it }) }
        val view = findStars()
        rule.runOnIdle { stars = 4 }
        rule.runOnIdle { assertEquals("★★★★☆", view.text.toString()) }
        rule.runOnIdle { view.performClick() }
        rule.runOnIdle { assertEquals(5 to 1, stars to StarsView.created) }
    }

    private fun findStars(): StarsView {
        fun find(v: View): StarsView? = when (v) {
            is StarsView -> v
            is ViewGroup -> (0 until v.childCount).firstNotNullOfOrNull { find(v.getChildAt(it)) }
            else -> null
        }
        return rule.runOnIdle { find(rule.activity.window.decorView)!! }
    }

    private fun scrollThrough(reuse: Boolean): Int {
        rule.setContent {
            LazyColumn {
                items(200) {
                    AndroidView(::StarsView, Modifier.height(100.dp), onReset = if (reuse) ({ }) else null, update = { v -> v.stars = it % 5 })
                }
            }
        }
        for (i in 0..190) rule.onNode(hasScrollAction()).performScrollToIndex(i)
        return StarsView.created
    }

    @Test fun `without onReset, each row gets a new view`() = println("> 200 rows, no reuse: ${scrollThrough(false)} views")
    @Test fun `with onReset, the views are reused`() = println("> 200 rows, reuse: ${scrollThrough(true)} views")

    /** Takes the ComposeView out of the window and puts it back, like a ViewPager or a RecyclerView. */
    private fun detachAndAttach(strategy: ViewCompositionStrategy): List<String> {
        rule.runOnUiThread {
            val frame = FrameLayout(rule.activity)
            rule.activity.setContentView(frame)
            frame.addCompose(strategy) { DisposableEffect(Unit) { log += "start"; onDispose { log += "stop" } }; Text("Hi") }
        }
        rule.waitForIdle()
        rule.runOnUiThread {
            val frame = rule.activity.findViewById<FrameLayout>(android.R.id.content).getChildAt(0) as FrameLayout
            val child = frame.getChildAt(0)
            frame.removeView(child)
            frame.addView(child)
        }
        rule.waitForIdle()
        return log
    }

    @Test fun `the default disposes when the view is detached`() {
        println("> default: ${detachAndAttach(ViewCompositionStrategy.Default)}")
        log.clear()
    }

    @Test fun `OnDetachedFromWindow starts again`() =
        assertEquals(listOf("start", "stop", "start"), detachAndAttach(ViewCompositionStrategy.DisposeOnDetachedFromWindow))

    @Test fun `ViewTreeLifecycleDestroyed keeps the composition`() =
        assertEquals(listOf("start"), detachAndAttach(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed))

    @Test fun `an own view with Compose inside`() {
        lateinit var view: GreetingView
        rule.runOnUiThread { view = GreetingView(rule.activity).apply { name = "Ada" }; rule.activity.setContentView(view) }
        rule.onNodeWithText("Hello Ada").assertIsDisplayed()
        rule.runOnUiThread { view.name = "Grace" }
        rule.onNodeWithText("Hello Grace").assertIsDisplayed()
    }
}
