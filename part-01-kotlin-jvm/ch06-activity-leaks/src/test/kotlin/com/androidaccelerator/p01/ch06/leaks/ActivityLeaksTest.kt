package com.androidaccelerator.p01.ch06.leaks

import android.app.Activity
import java.lang.ref.WeakReference
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ActivityLeaksTest {
    @After
    fun cleanUp() {
        CurrentScreen.activity = null
        Toaster.reset()
    }

    /** Opens and closes the screen, then asks the garbage collector whether it's gone. */
    private fun <T : Activity> leaks(type: Class<T>): Boolean {
        val closed = openAndClose(type)
        repeat(20) {
            System.gc()
            if (closed.get() == null) return false
            Thread.sleep(50)
        }
        return true
    }

    private fun <T : Activity> openAndClose(type: Class<T>): WeakReference<T> {
        val controller = Robolectric.buildActivity(type).create().start().resume()
        controller.pause().stop().destroy()
        return WeakReference(controller.get())
    }

    @Test fun `a screen that does nothing special is collected`() = assertEquals(false, leaks(Activity::class.java))

    @Test fun `leak 1 static field`() = assertEquals(true, leaks(StaticFieldActivity::class.java))
    @Test fun `leak 2 listener`() = assertEquals(true, leaks(ListenerActivity::class.java))
    @Test fun `leak 3 singleton with a context`() = assertEquals(true, leaks(SingletonContextActivity::class.java))
    @Test fun `leak 4 delayed message`() = assertEquals(true, leaks(DelayedMessageActivity::class.java))
    @Test fun `leak 5 running thread`() = assertEquals(true, leaks(ThreadActivity::class.java))

    @Test fun `fixed listener`() = assertEquals(false, leaks(FixedListenerActivity::class.java))
    @Test fun `fixed singleton`() = assertEquals(false, leaks(FixedSingletonContextActivity::class.java))
    @Test fun `fixed delayed message`() = assertEquals(false, leaks(FixedDelayedMessageActivity::class.java))
    @Test fun `fixed thread`() = assertEquals(false, leaks(FixedThreadActivity::class.java))
}
