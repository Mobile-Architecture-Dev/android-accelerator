package com.androidaccelerator.p05.ch06

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.util.Log
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.WindowManager
import android.view.inspector.WindowInspector
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.PopupWindow
import android.widget.TextView
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsAnimationCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsCompat.Type.ime
import androidx.core.view.WindowInsetsCompat.Type.navigationBars
import androidx.core.view.WindowInsetsCompat.Type.statusBars
import androidx.core.view.WindowInsetsCompat.Type.systemBars
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CopyOnWriteArrayList

@RunWith(AndroidJUnit4::class)
class WindowClaimsTest {
    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun <A : Activity> ActivityScenario<A>.main(block: (A) -> Unit) {
        var error: Throwable? = null
        onActivity { a -> error = runCatching { block(a) }.exceptionOrNull() }
        error?.let { throw it }
    }

    private fun report(text: String) = Log.i("Ch06", text).let { }

    @Test fun aDialogIsAWindowOfItsOwn() {
        ActivityScenario.launch(HostActivity::class.java).use { scenario ->
            scenario.main { it.setContentView(TextView(it)) }
            lateinit var dialog: Dialog
            scenario.main { dialog = Dialog(it).apply { setContentView(TextView(it).apply { text = "Hi" }); show() } }
            Thread.sleep(300)
            scenario.main {
                report("roots with a dialog: ${WindowInspector.getGlobalWindowViews().map { v -> v.javaClass.simpleName }}")
                assertNotSame(it.window, dialog.window)
                assertEquals(2, WindowInspector.getGlobalWindowViews().size)
                assertTrue("The dialog lives in the window that the activity token stands for",
                    dialog.window!!.attributes.type == WindowManager.LayoutParams.TYPE_APPLICATION)
                dialog.dismiss()
            }
            scenario.main {
                val popup = PopupWindow(TextView(it).apply { text = "Popup" }, 200, 100)
                popup.showAsDropDown(it.window.decorView)
                val roots = WindowInspector.getGlobalWindowViews().map { v -> v.javaClass.simpleName to (v.layoutParams as WindowManager.LayoutParams).type }
                report("roots with a popup: $roots")
                assertEquals(WindowManager.LayoutParams.TYPE_APPLICATION_PANEL, roots.last().second)
                popup.dismiss()
            }
        }
    }

    @Test fun theDecorViewIsTheRootOfTheTree() {
        ActivityScenario.launch(HostActivity::class.java).use { scenario ->
            val text = TextView(context)
            scenario.main { it.setContentView(text) }
            Thread.sleep(200)
            scenario.main {
                val chain = generateSequence<Any>(text) { v -> (v as? View)?.parent }.map { v -> v.javaClass.simpleName }.toList()
                report("from the text to the top: $chain")
                assertEquals("DecorView", chain[chain.size - 2])
                assertEquals("ViewRootImpl", chain.last())
            }
        }
    }

    private fun <A : HostActivity> bars(activity: Class<A>): Triple<Int, Insets, Pair<Int, Int>> {
        lateinit var result: Triple<Int, Insets, Pair<Int, Int>>
        ActivityScenario.launch(activity).use { scenario ->
            val content = FrameLayout(context)
            scenario.main { it.setContentView(content) }
            Thread.sleep(400)
            scenario.main {
                val place = IntArray(2).also { p -> content.getLocationInWindow(p) }
                result = Triple(place[1], ViewCompat.getRootWindowInsets(content)!!.getInsets(systemBars()), content.height to it.window.decorView.height)
            }
        }
        return result
    }

    @Test fun edgeToEdgeWithoutBeingAsked() {
        for (activity in listOf(HostActivity::class.java, OptOutActivity::class.java)) {
            val (top, bars, heights) = bars(activity)
            report("${activity.simpleName}: content starts at $top, bars=$bars, content and window: $heights")
            assertEquals("The content starts behind the status bar", 0, top)
            assertTrue(bars.top > 0)
            assertEquals(heights.second, heights.first)
        }
    }

    private fun insets(top: Int) = WindowInsetsCompat.Builder().setInsets(systemBars(), Insets.of(0, top, 0, 0)).build()

    @Test fun thePaddingThatGrows() {
        val wrong = View(context).apply { setPadding(0, 10, 0, 0); addBarsToPaddingWrong() }
        val right = View(context).apply { setPadding(0, 10, 0, 0); padForInsets(systemBars()) }
        repeat(3) { for (v in listOf(wrong, right)) ViewCompat.dispatchApplyWindowInsets(v, insets(top = 100)) }
        report("padding after three dispatches: wrong=${wrong.paddingTop} right=${right.paddingTop}")
        assertEquals(310, wrong.paddingTop)
        assertEquals(110, right.paddingTop)
    }

    @Test fun whoConsumesHidesItFromTheChildrenButNotFromTheSiblings() {
        val seen = mutableListOf<String>()
        fun FrameLayout.listen(name: String, consume: Boolean) = apply {
            ViewCompat.setOnApplyWindowInsetsListener(this) { _, insets ->
                seen += "$name ${insets.getInsets(systemBars()).top}"
                if (consume) WindowInsetsCompat.CONSUMED else insets
            }
        }
        val child = FrameLayout(context).listen("child", false)
        val first = FrameLayout(context).listen("first", true).apply { addView(child) }
        val second = FrameLayout(context).listen("second", false)
        val root = FrameLayout(context).apply { addView(first); addView(second) }
        ViewCompat.dispatchApplyWindowInsets(root, insets(top = 100))
        report("dispatch: $seen")
        assertEquals(listOf("first 100", "second 100"), seen)
    }

    @Test fun theKeyboardIsAnInset() {
        InstrumentationRegistry.getInstrumentation().uiAutomation
            .executeShellCommand("settings put secure show_ime_with_hard_keyboard 1").close()
        ActivityScenario.launch(HostActivity::class.java).use { scenario ->
            val edit = EditText(context)
            val content = FrameLayout(context).apply { addView(edit, MATCH_PARENT, 200) }
            val steps = CopyOnWriteArrayList<Int>()
            scenario.main {
                it.setContentView(content)
                ViewCompat.setWindowInsetsAnimationCallback(content, object : WindowInsetsAnimationCompat.Callback(DISPATCH_MODE_STOP) {
                    override fun onProgress(insets: WindowInsetsCompat, running: List<WindowInsetsAnimationCompat>) =
                        insets.also { i -> steps += i.getInsets(ime()).bottom }
                })
            }
            Thread.sleep(500)
            var before = 0
            scenario.main {
                before = content.height
                edit.requestFocus()
                WindowCompat.getInsetsController(it.window, edit).show(ime())
            }
            Thread.sleep(2500)
            scenario.main {
                val insets = ViewCompat.getRootWindowInsets(content)!!
                report("keyboard: visible=${insets.isVisible(ime())} ime=${insets.getInsets(ime()).bottom} nav=${insets.getInsets(navigationBars()).bottom} " +
                    "status=${insets.getInsets(statusBars()).top} content before=$before after=${content.height} steps=${steps.size} $steps")
                assertTrue(insets.isVisible(ime()))
                assertTrue("The keyboard includes the bar below it", insets.getInsets(ime()).bottom > insets.getInsets(navigationBars()).bottom)
                assertEquals("Edge-to-edge, the content keeps its size", before, content.height)
                assertTrue(steps.size > 3)
            }
        }
    }
}
