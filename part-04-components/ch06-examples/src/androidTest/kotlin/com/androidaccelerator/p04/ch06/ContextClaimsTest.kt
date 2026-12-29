package com.androidaccelerator.p04.ch06

import android.app.AlertDialog
import android.app.LocaleManager
import android.content.Context
import android.content.Intent
import android.hardware.display.DisplayManager
import android.os.LocaleList
import android.util.Log
import android.view.ContextThemeWrapper
import android.view.Display
import android.view.View
import android.view.WindowManager
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ContextClaimsTest {
    private val ins = InstrumentationRegistry.getInstrumentation()
    private val app: Context = ins.targetContext.applicationContext
    private lateinit var activity: PinkActivity
    private fun note(s: String) = Log.i("WhoAmI", s)

    @Before fun open() {
        PinkActivity.last = null
        app.startActivity(Intent(app, PinkActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
        waitUntil { PinkActivity.last?.hasWindowFocus() == true }
        activity = PinkActivity.last!!
    }
    @After fun close() = ins.runOnMainSync { activity.finish() }

    private fun waitUntil(what: () -> Boolean) {
        val end = System.currentTimeMillis() + 8_000
        while (!what()) { check(System.currentTimeMillis() < end) { "timeout" }; Thread.sleep(20) }
    }

    /** Runs on the Main Thread and hands back what was thrown. */
    private fun caught(block: () -> Unit): Throwable? {
        var t: Throwable? = null
        ins.runOnMainSync { try { block() } catch (e: Throwable) { t = e } }
        t?.let { note("${it.javaClass.simpleName}: ${it.message?.trim()}") }
        return t
    }

    @Test fun onions() {
        app.startService(Intent(app, QuietService::class.java)); waitUntil { QuietService.last != null }
        assertEquals(listOf("ContextApp", "ContextImpl"), app.onion())
        assertEquals("PinkActivity", activity.onion().first()); assertEquals("ContextImpl", activity.onion().last())
        assertEquals(listOf("QuietService", "ContextImpl"), QuietService.last!!.onion())
        assertSame(app, activity.applicationContext); assertSame(app, QuietService.last!!.applicationContext)
        note("onions ${activity.onion()}")
        app.stopService(Intent(app, QuietService::class.java))
    }

    @Test fun eachContextHasItsOwnTheme() {
        assertEquals("pink", activity.mood())
        assertNull("not the theme of the manifest, but the default of the system", app.mood())
        assertEquals("loud", ContextThemeWrapper(activity, R.style.LoudOverlay).mood())
        assertEquals("pink", activity.mood())
    }

    @Test fun dialogNeedsATokenFromAnActivity() {
        val e = caught { AlertDialog.Builder(app).setMessage("Hi").show() }
        assertTrue(e is WindowManager.BadTokenException)
        assertNull(caught { AlertDialog.Builder(activity).setMessage("Hi").show().dismiss() })
        assertNull("a wrapper around an activity is fine", caught { AlertDialog.Builder(ContextThemeWrapper(activity, R.style.LoudOverlay)).setMessage("Hi").show().dismiss() })
    }

    @Test fun dialogOfAFinishedActivity() {
        ins.runOnMainSync { activity.finish() }
        waitUntil { activity.isDestroyed }
        assertTrue(caught { AlertDialog.Builder(activity).setMessage("Too late").show() } is WindowManager.BadTokenException)
    }

    @Test fun startActivityWithoutAnActivityNeedsNewTask() {
        val e = caught { app.startActivity(Intent(app, OtherActivity::class.java)) }
        assertTrue(e!!.message!!.contains("FLAG_ACTIVITY_NEW_TASK"))
        assertNull(caught { activity.startActivity(Intent(activity, OtherActivity::class.java)) })
        assertNull(caught { app.startActivity(Intent(app, OtherActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) })
    }

    @Test fun viewsAreWrapped() {
        val v = View(ContextThemeWrapper(activity, R.style.LoudOverlay))
        assertFalse(v.context is PinkActivity)
        assertSame(activity, v.context.findActivity()); assertNull(app.findActivity())
    }

    @Test fun configurationContextsAreCopies() {
        assertEquals("Hallo", activity.inLanguage("de").getString(R.string.hello))
        assertEquals("Hello", activity.getString(R.string.hello))
        val before = app.getString(R.string.time_of_day)
        assertEquals("night", app.atNight().getString(R.string.time_of_day)); assertEquals(before, app.getString(R.string.time_of_day))
        note("theme of a configuration context: ${activity.inLanguage("de").mood()}, onion ${activity.inLanguage("de").onion()}")
        note("inLanguage applicationContext says ${activity.inLanguage("de").applicationContext.getString(R.string.hello)}")
        assertNull("the theme and the activity are lost", activity.inLanguage("de").mood()); assertNull(activity.inLanguage("de").findActivity())
        note("dialog on a configuration context: ${caught { AlertDialog.Builder(activity.inLanguage("de")).setMessage("Hi").show().dismiss() }}")
    }

    @Test fun wrapperKeepsTheActivityButSpeaksGerman() {
        val german = ContextThemeWrapper(activity, 0).apply { applyOverrideConfiguration(android.content.res.Configuration().apply { setLocale(java.util.Locale.GERMAN) }) }
        assertEquals("Hallo", german.getString(R.string.hello)); assertSame(activity, german.findActivity())
        assertEquals("pink", german.mood())
        assertNull(caught { AlertDialog.Builder(german).setMessage("Hallo").show().dismiss() })
    }

    @Test fun perAppLanguageReachesTheApplicationToo() {
        val locales = app.getSystemService(LocaleManager::class.java)
        try {
            locales.applicationLocales = LocaleList.forLanguageTags("de")
            waitUntil { app.getString(R.string.hello) == "Hallo" }
            waitUntil { PinkActivity.last !== activity && PinkActivity.last!!.getString(R.string.hello) == "Hallo" }
            activity = PinkActivity.last!!
        } finally { locales.applicationLocales = LocaleList.getEmptyLocaleList() }
        waitUntil { app.getString(R.string.hello) == "Hello" }
    }

    @Test fun onlyVisualContextsMayAskForTheScreen() {
        val display = app.getSystemService(DisplayManager::class.java).getDisplay(Display.DEFAULT_DISPLAY)
        val window = app.createDisplayContext(display).createWindowContext(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, null)
        note("isUiContext app=${app.isUiContext} activity=${activity.isUiContext} display=${app.createDisplayContext(display).isUiContext} window=${window.isUiContext}")
        assertTrue(activity.isUiContext); assertFalse(app.isUiContext); assertTrue(window.isUiContext)
        assertThrows(UnsupportedOperationException::class.java) { app.display }
        note("activity display ${activity.display?.displayId}")
    }

    @Test fun resourcesFollowTheirContext() {
        val a = activity.resources.configuration; val b = app.resources.configuration
        note("activity ${a.screenWidthDp}x${a.screenHeightDp} app ${b.screenWidthDp}x${b.screenHeightDp}")
        assertNotSame(activity.resources, app.resources)
    }
}
