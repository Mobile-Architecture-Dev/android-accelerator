package com.androidaccelerator.p04.ch01.mini

import com.androidaccelerator.p04.ch01.mini.Event.*
import org.junit.Assert.assertEquals
import org.junit.Test

class MiniLifecycleRegistryTest {
    private val registry = MiniLifecycleRegistry()
    private val said = mutableListOf<String>()
    private fun observer(name: String) = Observer { said += "$name $it" }
    private fun up() = listOf(ON_CREATE, ON_START, ON_RESUME).forEach(registry::handle)

    @Test fun `part A - an observer hears each step`() {
        registry.addObserver(observer("a")); up()
        assertEquals(listOf("a ON_CREATE", "a ON_START", "a ON_RESUME"), said)
        assertEquals(State.RESUMED, registry.state)
    }

    @Test fun `part A - nobody skips a step, even if the activity does`() {
        registry.addObserver(observer("a"))
        registry.handle(ON_CREATE); registry.handle(ON_RESUME)                    // ON_START was swallowed
        assertEquals(listOf("a ON_CREATE", "a ON_START", "a ON_RESUME"), said)
    }

    @Test fun `part B - a late observer catches up`() {
        up(); registry.addObserver(observer("late"))
        assertEquals(listOf("late ON_CREATE", "late ON_START", "late ON_RESUME"), said)
    }

    @Test fun `part B - after the end, nobody is told anything`() {
        registry.handle(ON_CREATE); registry.handle(ON_DESTROY); registry.addObserver(observer("too late"))
        assertEquals(emptyList<String>(), said)
    }

    @Test fun `part C - the way down is in reverse order`() {
        registry.addObserver(observer("a")); registry.addObserver(observer("b")); up(); said.clear()
        registry.handle(ON_PAUSE)
        assertEquals(listOf("b ON_PAUSE", "a ON_PAUSE"), said)
    }

    @Test fun `part D - an observer may leave while it's being called`() {
        lateinit var once: Observer
        once = Observer { said += "once $it"; registry.removeObserver(once) }
        registry.addObserver(once); registry.addObserver(observer("b")); up()
        assertEquals(listOf("once ON_CREATE", "b ON_CREATE", "b ON_START", "b ON_RESUME"), said)
    }

    @Test fun `part D - an observer may bring a friend`() {
        registry.addObserver { said += "a $it"; if (it == ON_START) registry.addObserver(observer("friend")) }
        registry.handle(ON_CREATE); registry.handle(ON_START)
        assertEquals(listOf("a ON_CREATE", "a ON_START", "friend ON_CREATE", "friend ON_START"), said)
    }

    @Test fun `part D - an observer may turn everything around`() {
        registry.addObserver { said += "a $it"; if (it == ON_START) registry.handle(ON_STOP) }
        registry.addObserver(observer("b"))
        registry.handle(ON_CREATE); registry.handle(ON_START)
        // b never hears about the start, because it was already over.
        assertEquals(listOf("a ON_CREATE", "b ON_CREATE", "a ON_START", "a ON_STOP"), said)
        assertEquals(State.CREATED, registry.state)
    }
}
