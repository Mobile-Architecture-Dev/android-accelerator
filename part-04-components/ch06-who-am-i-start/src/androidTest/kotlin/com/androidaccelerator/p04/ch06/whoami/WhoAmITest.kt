package com.androidaccelerator.p04.ch06.whoami

import android.content.Context
import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Locale

@RunWith(AndroidJUnit4::class)
class WhoAmITest {
    private val ins = InstrumentationRegistry.getInstrumentation()
    private val app: Context = ins.targetContext.applicationContext

    private fun waitUntil(ms: Long = 8_000, what: () -> Boolean): Boolean {
        val end = System.currentTimeMillis() + ms
        while (!what()) { if (System.currentTimeMillis() > end) return false; Thread.sleep(50) }
        return true
    }

    private fun open(): MainActivity {
        MainActivity.last = null
        app.startActivity(Intent(app, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
        assertTrue(waitUntil { MainActivity.last?.hasWindowFocus() == true })
        return MainActivity.last!!
    }

    private fun caught(block: () -> Unit): Throwable? {
        var t: Throwable? = null
        ins.runOnMainSync { try { block() } catch (e: Throwable) { t = e } }
        return t
    }

    @Test fun partA_dialogFromAWrappedButton() {
        val a = open()
        assertNull(caught { a.delete.performClick() })
        assertTrue(Dialogs.shown!!.isShowing)
        ins.runOnMainSync { Dialogs.shown!!.dismiss(); a.finish() }
    }

    @Test fun partA_noDialogWhenTheScreenIsGone() {
        val a = open()
        ins.runOnMainSync { a.finish() }
        assertTrue(waitUntil { a.isDestroyed })
        assertNull(caught { Dialogs.confirm(a.delete) })
    }

    /** Looks into the object: what does it hold after the screen is gone? */
    @Test fun partB_theSessionDoesNotHoldTheScreen() {
        val a = open()
        ins.runOnMainSync { a.finish() }
        assertTrue(waitUntil { a.isDestroyed })
        val held = Session::class.java.declaredFields.onEach { it.isAccessible = true }.map { it.get(Session) }
        assertTrue("Session still holds the destroyed activity", held.none { it === a })
        assertEquals("mina", Session.user); Session.preferences()
    }

    @Test fun partC_theInvoiceIsGermanAndTheAppIsNot() {
        val before = Locale.getDefault()
        val text = Invoice.total(app, 1234.5, "de-DE")
        assertEquals("Summe: 1.234,50 €", text.replace('\u00a0', ' '))
        assertEquals("Total: 5", app.getString(R.string.total, "5"))
        assertEquals(before, Locale.getDefault())
    }
}
