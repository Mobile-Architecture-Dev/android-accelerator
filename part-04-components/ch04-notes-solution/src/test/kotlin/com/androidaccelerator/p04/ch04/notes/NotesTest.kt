package com.androidaccelerator.p04.ch04.notes

import android.os.Bundle
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import androidx.lifecycle.ViewModelProvider
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

class HostActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { setTheme(androidx.appcompat.R.style.Theme_AppCompat); super.onCreate(savedInstanceState) }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NotesTest {
    private val controller = Robolectric.buildActivity(HostActivity::class.java).setup()
    private val manager get() = controller.get().supportFragmentManager
    private val notes get() = manager.findFragmentByTag("notes") as NotesFragment
    private val model get() = ViewModelProvider(notes)[NotesViewModel::class.java]
    private fun idle() = shadowOf(Looper.getMainLooper()).idle()
    private fun visitAnotherScreen() = manager.commit { setReorderingAllowed(true); replace(android.R.id.content, Fragment()); addToBackStack(null) }.also { idle() }
    private fun goBack() { manager.popBackStack(); idle() }

    init { manager.commit { replace(android.R.id.content, NotesFragment(), "notes") }; idle() }

    @Test fun `part A - one change, one stroke`() {
        repeat(2) { visitAnotherScreen(); goBack() }
        Paint.strokes = 0; model.add("Water the plants"); idle()
        assertEquals(1, Paint.strokes)
        assertEquals("Buy milk, Water the plants", notes.shownText())
    }

    @Test fun `part B - no views in the back stack`() {
        visitAnotherScreen(); assertFalse(notes.holdsViews())
        goBack(); assertTrue(notes.holdsViews()); assertEquals("Buy milk", notes.shownText())
    }

    @Test fun `part C - the answer arrives without a rotation`() { notes.askToDelete("Buy milk"); confirm(); assertEquals("", notes.shownText()) }

    @Test fun `part C - the answer arrives after a rotation`() {
        notes.askToDelete("Buy milk"); idle(); controller.recreate(); idle(); confirm()
        assertEquals("", notes.shownText())
    }

    private fun confirm() { idle(); (notes.childFragmentManager.findFragmentByTag("delete") as DeleteDialog).confirm(); idle() }
}
