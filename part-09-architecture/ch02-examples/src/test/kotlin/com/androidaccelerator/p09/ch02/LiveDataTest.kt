package com.androidaccelerator.p09.ch02

import androidx.lifecycle.Lifecycle.State
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.MutableLiveData
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.shadows.ShadowLooper

@RunWith(RobolectricTestRunner::class)
class LiveDataTest {
    private class Screen(state: State) : LifecycleOwner {
        val registry = LifecycleRegistry(this).also { it.currentState = state }
        override val lifecycle: Lifecycle get() = registry
    }

    @Test fun `a new observer gets the old event`() {
        val message = MutableLiveData<String>()
        val first = Screen(State.RESUMED); val second = Screen(State.RESUMED); val shown = mutableListOf<String>()
        message.observe(first) { shown += "first: $it" }
        message.value = "Saved!"
        first.registry.currentState = State.DESTROYED // 👈 rotation
        message.observe(second) { shown += "second: $it" }
        assertEquals(listOf("first: Saved!", "second: Saved!"), shown)
    }

    @Test fun `three posts, one arrives`() {
        val data = MutableLiveData<Int>(); val seen = mutableListOf<Int>()
        data.observeForever { seen += it }
        data.postValue(1); data.postValue(2); data.postValue(3)
        assertEquals(emptyList<Int>(), seen)
        ShadowLooper.idleMainLooper()
        assertEquals(listOf(3), seen)
        data.value = 4; data.value = 5
        assertEquals(listOf(3, 4, 5), seen)
    }

    @Test fun `post and then set, and the older one wins`() {
        val data = MutableLiveData<String>()
        data.postValue("posted first"); data.value = "set second"
        assertEquals("set second", data.value)
        ShadowLooper.idleMainLooper()
        assertEquals("posted first", data.value)
    }

    @Test fun `in the background nothing comes, and then only the last one`() {
        val data = MutableLiveData<Int>(); val screen = Screen(State.CREATED); val seen = mutableListOf<Int>()
        data.observe(screen) { seen += it }
        data.value = 1; data.value = 2
        assertEquals(emptyList<Int>(), seen)
        screen.registry.currentState = State.STARTED
        assertEquals(listOf(2), seen)
        screen.registry.currentState = State.CREATED; screen.registry.currentState = State.STARTED
        assertEquals(listOf(2), seen) // 👈 the version is the same, so it stays quiet
    }

    @Test fun `a late observer catches up, step by step`() {
        val screen = Screen(State.RESUMED); val events = mutableListOf<String>()
        screen.registry.addObserver(LifecycleEventObserver { _, event -> events += event.name })
        assertEquals(listOf("ON_CREATE", "ON_START", "ON_RESUME"), events)
    }

    @Test fun `up in the order of joining, down in reverse`() {
        val screen = Screen(State.CREATED); val events = mutableListOf<String>()
        for (name in listOf("A", "B")) screen.registry.addObserver(LifecycleEventObserver { _, e -> events += "$name ${e.name}" })
        events.clear()
        screen.registry.currentState = State.STARTED
        screen.registry.currentState = State.CREATED
        assertEquals(listOf("A ON_START", "B ON_START", "B ON_STOP", "A ON_STOP"), events)
    }
}
