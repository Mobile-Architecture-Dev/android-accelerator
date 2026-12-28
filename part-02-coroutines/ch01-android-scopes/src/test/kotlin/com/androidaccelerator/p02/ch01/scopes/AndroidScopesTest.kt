package com.androidaccelerator.p02.ch01.scopes

import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AndroidScopesTest {
    private val main = shadowOf(Looper.getMainLooper())

    @Test fun `immediate runs now, Main waits for its turn in the queue`() {
        val log = mutableListOf<String>()
        MainScope().greet(log)
        assertEquals(listOf("A", "C: Main.immediate", "D"), log)
        main.idle()
        assertEquals(listOf("A", "C: Main.immediate", "D", "B: Main"), log)
    }

    @Test fun `a ViewModel loads and updates on the main thread`() {
        val viewModel = ProfileViewModel(::slowName)
        viewModel.load()
        assertEquals("Loading…", viewModel.title)
        main.idleFor(Duration.ofSeconds(2))
        assertEquals("Mina", viewModel.title)
    }

    @Test fun `clearing the ViewModel cancels its coroutines`() {
        val store = ViewModelStore()
        val viewModel = ProfileViewModel(::slowName)
        store.put("profile", viewModel)
        val job = viewModel.load()
        store.clear()
        main.idleFor(Duration.ofSeconds(2))
        assertTrue(job.isCancelled)
        assertEquals("Loading…", viewModel.title)
    }

    class HostActivity : AppCompatActivity() {
        override fun onCreate(savedInstanceState: android.os.Bundle?) {
            setTheme(androidx.appcompat.R.style.Theme_AppCompat)
            super.onCreate(savedInstanceState)
        }
    }

    @Test fun `lifecycleScope ends with onDestroy, not with onStop`() {
        val controller = Robolectric.buildActivity(HostActivity::class.java).setup()
        val job = controller.get().lifecycleScope.launch { delay(60_000) }
        controller.pause().stop()
        main.idle()
        assertFalse(job.isCancelled)
        controller.destroy()
        main.idle()
        assertTrue(job.isCancelled)
    }
}
