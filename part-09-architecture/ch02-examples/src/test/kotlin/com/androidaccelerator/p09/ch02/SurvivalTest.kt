package com.androidaccelerator.p09.ch02

import android.os.Bundle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SurvivalTest {
    private fun start(saved: Bundle? = null) = Robolectric.buildActivity(MainActivity::class.java).run { if (saved == null) setup() else setup(saved) }

    @Test fun `a new activity gets the old store`() {
        val controller = start()
        val activity = controller.get(); val store = activity.viewModelStore; val notes = activity.notes
        controller.recreate()
        assertNotSame(activity, controller.get())
        assertSame(store, controller.get().viewModelStore)
        assertSame(notes, controller.get().notes)
        assertFalse(notes.cleared)
    }

    @Test fun `it isn't in the bundle, it's in the last non configuration instance`() {
        val controller = start(); controller.get().notes
        assertNull(controller.get().inherited)
        controller.recreate()
        assertEquals("androidx.activity.ComponentActivity${'$'}NonConfigurationInstances", controller.get().inherited)
        assertNull(controller.get().lastNonConfigurationInstance) // 👈 after onResume, the framework has let go of it
    }

    @Test fun `finish clears, rotation doesn't`() {
        val controller = start(); val notes = controller.get().notes
        controller.recreate()
        assertFalse(notes.cleared)
        controller.get().finish()
        controller.pause().stop().destroy()
        assertTrue(notes.cleared)
    }

    @Test fun `after the death of the process, only the handle is left`() {
        val saved = Bundle()
        val first = start(); val old = first.get().notes; old.onDraftChange("Call mom")
        first.pause().stop().saveInstanceState(saved)
        val new = start(saved).get().notes // 👈 another activity, without the old one's store: that's what a new process looks like
        assertNotSame(old, new)
        assertEquals("Call mom", new.draft.value)
    }

    @Test fun `what comes after saving is lost`() {
        val saved = Bundle()
        val first = start(); first.get().notes.onDraftChange("Call mom")
        first.pause().stop().saveInstanceState(saved)
        first.get().notes.onDraftChange("Call mom at 8") // 👈 for example a late answer from the network
        assertEquals("Call mom", start(saved).get().notes.draft.value)
    }

    @Test fun `the way into the bundle`() {
        val saved = Bundle()
        val first = start(); first.get().notes.onDraftChange("Call mom")
        first.pause().stop().saveInstanceState(saved)
        val registry = saved.getBundle("androidx.lifecycle.BundlableSavedStateRegistry.key")!!
        val handles = registry.getBundle("androidx.lifecycle.internal.SavedStateHandlesProvider")!!
        val ours = handles.getBundle(handles.keySet().single())!!
        println("PATH " + registry.keySet() + " / " + handles.keySet() + " / " + ours.keySet())
        assertEquals("Call mom", ours.getString("draft"))
    }

    class Plain : ViewModel()

    @Test fun `one type, two keys, two ViewModels`() {
        val owner = object : ViewModelStoreOwner { override val viewModelStore = ViewModelStore() }
        val provider = ViewModelProvider(owner, ViewModelProvider.NewInstanceFactory())
        assertSame(provider[Plain::class.java], provider[Plain::class.java])
        assertNotSame(provider["left", Plain::class.java], provider["right", Plain::class.java])
        println("STORE " + owner.viewModelStore)
    }
}
