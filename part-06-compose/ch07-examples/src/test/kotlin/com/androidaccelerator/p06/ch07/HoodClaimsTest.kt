package com.androidaccelerator.p06.ch07

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Composer
import androidx.compose.runtime.currentComposer
import androidx.compose.runtime.Composition
import androidx.compose.runtime.MonotonicFrameClock
import androidx.compose.runtime.Recomposer
import androidx.compose.runtime.currentCompositeKeyHashCode
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class HoodClaimsTest {
    @get:Rule val rule = createComposeRule()

    private fun signature(name: String) = Class.forName("com.androidaccelerator.p06.ch07.GreetingKt").declaredMethods
        .single { it.name == name }.let { m -> m.parameterTypes.map { it.simpleName } to m.returnType.simpleName }

    @Test fun `the compiler adds parameters`() {
        assertEquals(listOf("String", "Composer", "int") to "void", signature("Greeting"))
        assertEquals(listOf("String", "int", "Composer", "int", "int") to "void", signature("WithDefault"))
        assertEquals(listOf("int", "Composer", "int") to "int", signature("doubled"))
    }

    /** What the compiler writes, called by hand. */
    @Test fun `a composable is a function with a composer`() {
        val method = Class.forName("com.androidaccelerator.p06.ch07.GreetingKt")
            .getMethod("Greeting", String::class.java, Composer::class.java, Int::class.java)
        rule.setContent { method.invoke(null, "Ada", currentComposer, 0) }
        rule.onNodeWithText("Hello Ada").assertIsDisplayed()
    }

    @Test fun `three phases, and each has its own readers`() {
        val runs = mutableListOf<String>()
        val inComposition = mutableIntStateOf(0); val inLayout = mutableIntStateOf(0); val inDraw = mutableIntStateOf(0)
        rule.setContent {
            inComposition.intValue; runs += "composition"
            BasicText("Hi", Modifier
                .layout { m, c -> inLayout.intValue; runs += "layout"; val p = m.measure(c); layout(p.width, p.height) { p.place(0, 0) } }
                .drawBehind { inDraw.intValue; runs += "draw"; drawRect(Color.Red) })
        }
        rule.onRoot().captureToImage()                    // makes sure that something is drawn
        fun after(change: () -> Unit): List<String> { rule.runOnIdle { runs.clear(); change() }; rule.onRoot().captureToImage(); return runs.distinct() }
        println("> composition read: ${after { inComposition.intValue++ }}")
        println("> layout read: ${after { inLayout.intValue++ }}")
        println("> draw read: ${after { inDraw.intValue++ }}")
        assertEquals(listOf("draw"), after { inDraw.intValue++ })
        assertEquals("layout", after { inLayout.intValue++ }.first())
    }

    @Composable private fun Counter(name: String, log: MutableList<String>) {
        val born = remember { name }
        log += "$name has the memory of $born"
    }

    @Test fun `memory belongs to the place in the code`() {
        val log = mutableListOf<String>()
        var first by mutableStateOf(true)
        rule.setContent {
            Counter("A", log); Counter("B", log)                       // the same function, two places, two memories
            val name = if (first) "C" else "D"
            Counter(name, log)                                         // one place: the memory stays
            if (first) Counter("E", log) else Counter("F", log)        // two places
        }
        rule.runOnIdle { log.clear(); first = false }
        rule.runOnIdle { assertEquals(listOf("D has the memory of C", "F has the memory of F"), log) }
    }

    @Test fun `two calls, two keys`() {
        val hashes = mutableListOf<Any>()
        rule.setContent { hashes += currentCompositeKeyHashCode; key("x") { hashes += currentCompositeKeyHashCode } }
        rule.runOnIdle { assertNotEquals(hashes[0], hashes[1]) }
    }

    /** A composition without a screen: root node, applier, recomposer. */
    private fun textTree(content: @Composable () -> Unit, block: suspend (TextNode, MutableList<String>, suspend () -> Unit) -> Unit) = runBlocking {
        val clock = object : MonotonicFrameClock {
            override suspend fun <R> withFrameNanos(onFrame: (Long) -> R): R { yield(); return onFrame(System.nanoTime()) }
        }
        val log = mutableListOf<String>()
        val root = TextNode("root")
        val recomposer = Recomposer(coroutineContext)
        val job = launch(clock, start = CoroutineStart.UNDISPATCHED) { recomposer.runRecomposeAndApplyChanges() }
        val composition = Composition(TextApplier(root, log), recomposer)
        composition.setContent(content)
        block(root, log) { Snapshot.sendApplyNotifications(); repeat(10) { yield() } }
        composition.dispose()
        recomposer.cancel()
        job.cancelAndJoin()
    }

    @Test fun `the runtime builds any tree`() {
        var names by mutableStateOf(listOf("a", "b", "c"))
        textTree({ Item("list") { names.forEach { key(it) { Item(it) } } } }) { root, log, settle ->
            assertEquals("root[list[a, b, c]]", "$root")
            println("> first: $log"); log.clear()
            names = listOf("c", "a", "b"); settle()
            assertEquals("root[list[c, a, b]]", "$root")
            println("> moved: $log"); log.clear()
            names = listOf("c", "b"); settle()
            println("> removed: $log")
            assertEquals("root[list[c, b]]", "$root")
        }
    }

    @Test fun `a gap buffer is fast where it was last`() {
        val buffer = GapBuffer(1_000)
        ('a'..'e').forEachIndexed { i, c -> buffer.insert(i, c) }
        assertEquals(0, buffer.moved)
        buffer.insert(2, 'X')
        assertEquals(3, buffer.moved)                 // c, d, e went to the other side of the gap
        buffer.insert(3, 'Y')
        assertEquals(3, buffer.moved)                 // the gap was there already
        assertEquals("abXYcde".toList(), buffer.toList())
        val small = GapBuffer(8)
        "abcde".forEachIndexed { i, c -> small.insert(i, c) }
        println("> before: ${small.picture()}"); small.insert(2, 'X'); println("> after: ${small.picture()}")
    }
}
