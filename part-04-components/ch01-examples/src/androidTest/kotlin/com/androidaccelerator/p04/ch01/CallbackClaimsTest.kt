package com.androidaccelerator.p04.ch01

import android.app.Activity
import android.app.AlertDialog
import android.app.PictureInPictureParams
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.androidaccelerator.p04.ch01.buggy.PlayerScreen as BuggyPlayerScreen
import com.androidaccelerator.p04.ch01.fixed.PlayerScreen as FixedPlayerScreen
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CallbackClaimsTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context: Context = instrumentation.targetContext
    private val opened = mutableListOf<Activity>()

    private fun shell(command: String) = android.os.ParcelFileDescriptor.AutoCloseInputStream(
        instrumentation.uiAutomation.executeShellCommand(command)).bufferedReader().readText()
    private inline fun <reified T : Activity> open(): T =
        (instrumentation.startActivitySync(Intent(context, T::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) as T).also { opened += it }
    private fun <T : Activity> T.ui(block: T.() -> Unit) = instrumentation.runOnMainSync { block() }

    /** Waits until nothing new has been said for a while, and returns what was said since [Script.clear]. */
    private fun listen(title: String, block: () -> Unit): List<String> {
        settle(); Script.clear(); block(); settle()
        return Script.read().also { Log.i("CLAIM", "$title: ${it.joinToString(" | ")}") }
    }
    private fun settle() { var size = -1; while (size != Script.read().size) { size = Script.read().size; Thread.sleep(800) } }

    @Before fun wake() { shell("input keyevent KEYCODE_WAKEUP"); shell("wm dismiss-keyguard"); shell("settings put system accelerometer_rotation 0") }
    @After fun close() { opened.forEach { a -> a.ui { finish() } }; shell("settings put system user_rotation 0"); settle() }

    @Test fun first_start_and_back() {
        val up = listen("start") { open<ScreenB>() }
        assertEquals(listOf("B onCreate", "B onStart", "B onResume"), up)
        val down = listen("finish") { opened.last().ui { finish() } }
        assertEquals(listOf("B onPause", "B onStop", "B onDestroy, finishing true, rotating false"), down)
    }

    @Test fun a_opens_b_and_back() {
        val a = open<ScreenA>()
        val go = listen("A opens B") { a.ui { startActivity(Intent(this, ScreenB::class.java)) } }
        assertEquals(listOf("A onUserLeaveHint", "A onPause", "B onCreate", "B onStart", "B onResume", "A onStop", "A onSaveInstanceState"), go)
        val back = listen("back from B") { shell("input keyevent KEYCODE_BACK") }
        assertEquals(listOf("B onPause", "A onRestart", "A onStart", "A onResume", "B onStop", "B onDestroy, finishing true, rotating false"), back)
    }

    @Test fun glass_only_pauses_a() {
        val a = open<ScreenA>()
        val go = listen("A opens a translucent screen") { a.ui { startActivity(Intent(this, GlassScreen::class.java)) } }
        assertEquals(listOf("A onUserLeaveHint", "A onPause", "Glass onCreate", "Glass onStart", "Glass onResume"), go)
        val back = listen("back from the translucent screen") { shell("input keyevent KEYCODE_BACK") }
        assertEquals(listOf("Glass onPause", "A onResume", "Glass onStop", "Glass onDestroy, finishing true, rotating false"), back)
    }

    @Test fun home_and_return() {
        open<ScreenA>()
        val home = listen("Home") { shell("input keyevent KEYCODE_HOME") }
        assertEquals(listOf("A onUserLeaveHint", "A onPause", "A onStop", "A onSaveInstanceState"), home)
        val back = listen("return from Home") { shell("am start -n ${context.packageName}/.ScreenA -a android.intent.action.MAIN -c android.intent.category.LAUNCHER") }
        assertEquals(listOf("A onRestart", "A onStart", "A onResume"), back.filter { it != "A onNewIntent" && it != "A onPause" }.distinct())
    }

    /** From the launcher, Back only moves the task away (Android 12+). Not so if somebody else has started it. */
    @Test fun back_finishes_a_root_screen_that_the_launcher_did_not_start() {
        shell("am start -W -n ${context.packageName}/.ScreenA -a android.intent.action.MAIN -c android.intent.category.LAUNCHER")
        val back = listen("Back on a root screen, started by the shell") { shell("input keyevent KEYCODE_BACK") }
        assertEquals("A onDestroy, finishing true, rotating false", back.last())
    }

    @Test fun a_dialog_of_our_own_changes_nothing() {
        val a = open<ScreenA>()
        lateinit var dialog: AlertDialog
        assertEquals(emptyList<String>(), listen("own dialog") { a.ui { dialog = AlertDialog.Builder(this).setMessage("Hi").show() } })
        a.ui { dialog.dismiss() }
    }

    @Test fun a_permission_dialog_pauses() {
        val a = open<ScreenA>()
        val ask = listen("permission dialog") { a.ui { requestPermissions(arrayOf(android.Manifest.permission.CAMERA), 1) } }
        assertEquals(listOf("A onPause"), ask.filter { it != "A onUserLeaveHint" })
        val back = listen("permission dialog closed") { shell("input keyevent KEYCODE_BACK") }
        assertEquals(listOf("A onResume"), back)
    }

    @Test fun rotation_destroys_and_creates() {
        val b = open<ScreenB>()
        val turn = listen("rotation") { shell("settings put system user_rotation 1") }
        assertEquals(listOf("B onPause", "B onStop", "B onSaveInstanceState", "B onDestroy, finishing false, rotating true",
            "B onCreate(bundle)", "B onStart", "B onRestoreInstanceState", "B onResume"), turn)
        assertTrue(b.isDestroyed)
        shell("input keyevent KEYCODE_BACK")
    }

    @Test fun picture_in_picture_is_paused_but_not_stopped() {
        val a = open<ScreenA>()
        val pip = listen("picture in picture") { a.ui { enterPictureInPictureMode(PictureInPictureParams.Builder().build()) } }
        assertTrue("A onPause" in pip); assertFalse("A onStop" in pip)
    }

    @Test fun a_new_intent_pauses_first() {
        val a = open<ScreenA>()
        val again = listen("new intent for a singleTop screen") { a.ui { startActivity(Intent(this, ScreenA::class.java)) } }
        assertEquals(listOf("A onPause", "A onNewIntent", "A onResume"), again)
    }

    @Test fun finish_in_onCreate_skips_the_middle() {
        val short = listen("finish() in onCreate") { context.startActivity(Intent(context, BouncerScreen::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        assertEquals(listOf("Bouncer onCreate", "Bouncer onDestroy, finishing true, rotating false"), short)
    }

    @Test fun observers_come_after_on_the_way_up_and_before_on_the_way_down() {
        val said = listen("observer order") { open<OrderScreen>().ui { finish() } }
        assertEquals(listOf(
            "activity onCreate, INITIALIZED", "observer ON_CREATE",
            "activity onStart, CREATED", "observer ON_START",
            "activity onResume, STARTED", "observer ON_RESUME",
            "observer ON_PAUSE", "activity onPause, STARTED",
            "observer ON_STOP", "activity onStop, CREATED",
            "observer ON_DESTROY", "activity onDestroy, DESTROYED"), said)
    }

    @Test fun the_buggy_player_stays_silent_after_the_first_pause() {
        val buggy = open<BuggyPlayerScreen>(); assertTrue(buggy.player.isPlaying)
        buggy.ui { startActivity(Intent(this, GlassScreen::class.java)) }; settle(); shell("input keyevent KEYCODE_BACK"); settle()
        assertFalse("buggy: silent after the return", buggy.player.isPlaying)
        val fixed = open<FixedPlayerScreen>(); assertTrue(fixed.player.isPlaying)
        fixed.ui { startActivity(Intent(this, GlassScreen::class.java)) }; settle()
        assertTrue("fixed: plays on while it's visible", fixed.player.isPlaying)
        shell("input keyevent KEYCODE_BACK"); settle()
        fixed.ui { startActivity(Intent(this, ScreenB::class.java)) }; settle(); assertFalse(fixed.player.isPlaying)
        shell("input keyevent KEYCODE_BACK"); settle(); assertTrue(fixed.player.isPlaying)
    }
}
