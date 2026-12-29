package com.androidaccelerator.p04.ch07

import android.Manifest.permission.ACCESS_LOCAL_NETWORK
import android.Manifest.permission.CAMERA
import android.Manifest.permission.POST_NOTIFICATIONS
import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.ParcelFileDescriptor
import android.util.Log
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.androidaccelerator.p04.ch07.nosy.NosySdk
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.net.InetSocketAddress
import java.net.Socket

@RunWith(AndroidJUnit4::class)
class PermissionClaimsTest {
    private val ins = InstrumentationRegistry.getInstrumentation()
    private val app: Context = ins.targetContext.applicationContext
    private fun note(s: String) = Log.i("DoorPolicy", s)

    private fun shell(cmd: String) = ParcelFileDescriptor.AutoCloseInputStream(ins.uiAutomation.executeShellCommand(cmd)).use { it.reader().readText() }
    private fun waitUntil(ms: Long = 8_000, what: () -> Boolean): Boolean {
        val end = System.currentTimeMillis() + ms
        while (!what()) { if (System.currentTimeMillis() > end) return false; Thread.sleep(50) }
        return true
    }

    private fun open(): AskActivity {
        AskActivity.last = null
        app.startActivity(Intent(app, AskActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
        assertTrue(waitUntil { AskActivity.last?.hasWindowFocus() == true })
        return AskActivity.last!!
    }

    private fun button(id: String): AccessibilityNodeInfo? = ins.uiAutomation.rootInActiveWindow
        ?.findAccessibilityNodeInfosByViewId("com.android.permissioncontroller:id/$id")?.firstOrNull()

    /** Asks, presses the button if the dialog comes, and hands back whether there was one. */
    private fun AskActivity.askAndPress(permission: String, vararg ids: String): Boolean {
        val before = answers.size
        ins.runOnMainSync { ask.launch(permission) }
        var shown = false
        waitUntil(6_000) {
            val b = ids.firstNotNullOfOrNull { button(it) }
            if (b != null) { shown = true; b.performAction(AccessibilityNodeInfo.ACTION_CLICK) }
            answers.size > before
        }
        assertTrue("an answer always comes", waitUntil { answers.size > before })
        return shown
    }

    @After fun close() { ins.runOnMainSync { AskActivity.last?.finish() } }

    @Test fun mergedManifest() {
        val info = app.packageManager.getPackageInfo(app.packageName, PackageManager.GET_PERMISSIONS or PackageManager.GET_ACTIVITIES or PackageManager.GET_PROVIDERS)
        val asked = info.requestedPermissions!!.toList(); note("requested $asked")
        assertFalse("android.permission.RECORD_AUDIO" in asked); assertFalse("android.permission.READ_PHONE_STATE" in asked)
        assertTrue("it came with the library", "android.permission.INTERNET" in asked)
        assertFalse(info.activities!!.first { it.name.endsWith("SurveyActivity") }.exported)
        assertFalse(NosySdk.started)
    }

    @Test fun twoTimesNoMeansNever() {
        val a = open()
        assertFalse(a.has(CAMERA))
        val r0 = a.shouldShowRequestPermissionRationale(CAMERA)
        val d1 = a.askAndPress(CAMERA, "permission_deny_button"); val r1 = a.shouldShowRequestPermissionRationale(CAMERA)
        val d2 = a.askAndPress(CAMERA, "permission_deny_and_dont_ask_again_button", "permission_deny_button"); val r2 = a.shouldShowRequestPermissionRationale(CAMERA)
        val d3 = a.askAndPress(CAMERA, "permission_deny_button"); val r3 = a.shouldShowRequestPermissionRationale(CAMERA)
        note("rationale $r0 | dialog $d1 $r1 | dialog $d2 $r2 | dialog $d3 $r3 | answers ${a.answers}")
        assertEquals(listOf(false, true, false, false), listOf(r0, r1, r2, r3))
        assertEquals(listOf(true, true, false), listOf(d1, d2, d3))
        assertEquals(listOf(false, false, false), a.answers.toList())
    }

    @Test fun notificationsAreOffAtFirst() {
        assertFalse(app.has(POST_NOTIFICATIONS))
        assertFalse(app.getSystemService(NotificationManager::class.java).areNotificationsEnabled())
    }

    @Test fun exactAlarmsAreOffAtFirst() {
        val alarms = app.getSystemService(AlarmManager::class.java)
        assertFalse(alarms.canScheduleExactAlarms())
        val pi = PendingIntent.getBroadcast(app, 0, Intent("RING").setPackage(app.packageName), PendingIntent.FLAG_IMMUTABLE)
        val e = assertThrows(SecurityException::class.java) { alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + 60_000, pi) }
        note("exact alarm: ${e.message}")
        alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + 60_000, pi)
        alarms.cancel(pi)
    }

    /** 10.0.2.2 is your computer, seen from the emulator. So it's a device in the local network. */
    private fun connect(): String = System.nanoTime().let { t ->
        val r = runCatching { Socket().use { it.connect(InetSocketAddress("10.0.2.2", 8099), 4_000) } }
        (r.exceptionOrNull()?.toString() ?: "connected") + " after ${(System.nanoTime() - t) / 1_000_000} ms"
    }

    @Test fun localNetworkIsClosedAtFirst() {
        val without = connect(); note("local network without permission: $without")
        assertFalse(without.startsWith("connected"))
        shell("pm grant ${app.packageName} $ACCESS_LOCAL_NETWORK")
        note("local network with permission: ${connect()}")
    }

    @Test fun selectedPhotosAreNotAllPhotos() {
        assertEquals(PhotoAccess.None, app.photoAccess())
        shell("pm grant ${app.packageName} android.permission.READ_MEDIA_VISUAL_USER_SELECTED")
        assertEquals(PhotoAccess.Selected, app.photoAccess())
        assertFalse(app.has("android.permission.READ_MEDIA_IMAGES"))
    }

    @Test fun photoPickerNeedsNoPermission() {
        val a = open()
        ins.runOnMainSync { a.choosePhoto() }
        assertTrue("the picker is in front", waitUntil { !a.hasWindowFocus() })
        Thread.sleep(1_000); note("picker belongs to ${ins.uiAutomation.rootInActiveWindow?.packageName}")
        shell("input keyevent KEYCODE_BACK")
    }
}
