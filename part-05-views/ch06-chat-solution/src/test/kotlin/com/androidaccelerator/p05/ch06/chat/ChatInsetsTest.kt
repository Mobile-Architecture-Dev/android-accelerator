package com.androidaccelerator.p05.ch06.chat

import android.content.Context
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsCompat.Type.displayCutout
import androidx.core.view.WindowInsetsCompat.Type.ime
import androidx.core.view.WindowInsetsCompat.Type.navigationBars
import androidx.core.view.WindowInsetsCompat.Type.statusBars
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ChatInsetsTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private val title = TextView(context).apply { setPadding(16, 16, 16, 16) }
    private val messages = ScrollView(context).apply { setPadding(8, 0, 8, 0) }
    private val input = LinearLayout(context).apply { setPadding(16, 8, 16, 8) }
    private val root = FrameLayout(context).apply {
        listOf(title, messages, input).forEach { addView(it) }
        ChatInsets.apply(title, messages, input)
    }

    private fun send(status: Int = 0, navigation: Int = 0, keyboard: Int = 0, cutoutLeft: Int = 0) {
        val insets = WindowInsetsCompat.Builder()
            .setInsets(statusBars(), Insets.of(0, status, 0, 0))
            .setInsets(navigationBars(), Insets.of(0, 0, 0, navigation))
            .setInsets(ime(), Insets.of(0, 0, 0, keyboard))
            .setInsets(displayCutout(), Insets.of(cutoutLeft, 0, 0, 0))
            .build()
        ViewCompat.dispatchApplyWindowInsets(root, insets)
    }

    private fun View.padding() = listOf(paddingLeft, paddingTop, paddingRight, paddingBottom)

    @Test fun `the title goes below the status bar, and keeps its own padding`() {
        send(status = 60, navigation = 48)
        assertEquals(listOf(16, 76, 16, 16), title.padding())
    }

    @Test fun `without a keyboard, the input stays above the navigation bar`() {
        send(status = 60, navigation = 48)
        assertEquals(listOf(16, 8, 16, 56), input.padding())
    }

    @Test fun `with a keyboard, the bar below it doesn't count again`() {
        send(status = 60, navigation = 48, keyboard = 700)
        assertEquals(708, input.paddingBottom)
    }

    @Test fun `and back again`() {
        repeat(3) {
            send(status = 60, navigation = 48, keyboard = 700)
            send(status = 60, navigation = 48)
        }
        assertEquals(76, title.paddingTop)
        assertEquals(56, input.paddingBottom)
    }

    @Test fun `in landscape, nothing hides behind the camera`() {
        send(status = 60, cutoutLeft = 90)
        assertEquals(listOf(106, 98, 106), listOf(title, messages, input).map { it.paddingLeft })
    }
}
