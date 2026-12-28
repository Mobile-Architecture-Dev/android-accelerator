package com.androidaccelerator.p03.ch08

import android.Manifest.permission.CAMERA
import android.Manifest.permission.INTERNET
import android.content.ComponentName
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager.PERMISSION_DENIED
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.os.IBinder
import android.os.ParcelFileDescriptor.AutoCloseInputStream
import android.provider.MediaStore
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit.SECONDS

@RunWith(AndroidJUnit4::class)
class SandboxClaimsTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context: Context = instrumentation.targetContext
    private fun say(text: String) { Log.i("CLAIM", text) }
    private fun shell(command: String) = AutoCloseInputStream(instrumentation.uiAutomation.executeShellCommand(command)).reader().readText()

    private fun <T> withStranger(block: (IStranger) -> T): T {
        val binder = CompletableFuture<IBinder>()
        val connection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName, service: IBinder) { binder.complete(service) }
            override fun onServiceDisconnected(name: ComponentName) {}
        }
        context.bindService(Intent(context, StrangerService::class.java), connection, Context.BIND_AUTO_CREATE)
        try { return block(IStranger.Stub.asInterface(binder.get(10, SECONDS))) } finally { context.unbindService(connection) }
    }

    @Test fun our_room_belongs_to_our_uid() {
        say("${badges()}, dataDir ${rightsOf(context.dataDir)}, diary ${rightsOf(context.diaryFile())}")
        val uid = context.applicationInfo.uid
        assertEquals("$uid:$uid 700", rightsOf(context.dataDir))
        assertTrue(badges().contains("untrusted_app"))
    }

    @Test fun other_rooms_seem_not_to_exist() {
        assertTrue(File("/data/data/${context.packageName}").exists())
        val other = File("/data/data/com.android.settings")
        say("settings: exists ${other.exists()}, /data/data: ${File("/data/data").list()?.toList()}")
        assertFalse(other.exists())
    }

    /** Linux says "everybody may read this file". SELinux still says no. */
    @Test fun selinux_can_say_no_when_the_file_rights_say_yes() {
        val rights = shell("ls -lZ /proc/stat").trim()
        val answer = runCatching { File("/proc/stat").readText() }.exceptionOrNull()
        say("$rights -> $answer")
        assertTrue(rights.startsWith("-r--r--r--"))
        assertTrue(answer!!.message!!.contains("EACCES"))
    }

    @Test fun a_stranger_with_another_uid_cannot_open_our_file() = withStranger {
        say("we: ${badges()}")
        say("stranger: ${it.whoAreYou()}")
        val answer = it.tryToOpen(context.diaryFile().path)
        say("open: $answer")
        assertTrue(answer.startsWith("FileNotFoundException"))
    }

    @Test fun buggy_the_check_on_another_thread_lets_the_stranger_in() = withStranger {
        assertTrue(it.tryToRead(com.androidaccelerator.p03.ch08.buggy.Diary(context)).startsWith("Dear diary"))
    }

    @Test fun fixed_the_check_on_the_binder_thread_stops_the_stranger() = withStranger {
        val answer = it.tryToRead(com.androidaccelerator.p03.ch08.fixed.Diary(context))
        say("fixed: $answer")
        assertTrue(answer.startsWith("SecurityException"))
    }

    @Test fun permissions_are_granted_in_different_ways() {
        assertEquals("normal: at the installation", PERMISSION_GRANTED, context.checkSelfPermission(INTERNET))
        assertEquals("signature: it's our own certificate", PERMISSION_GRANTED, context.checkSelfPermission(READ_DIARY))
        assertEquals("dangerous: nobody has asked the user", PERMISSION_DENIED, context.checkSelfPermission(CAMERA))
    }

    @Test fun checks_are_cached_in_our_process() {
        fun time(permission: String) = System.nanoTime().let { context.checkSelfPermission(permission); (System.nanoTime() - it) / 1000.0 }
        val permissions = listOf("BLUETOOTH", "VIBRATE", "NFC", "WAKE_LOCK", "SET_ALARM", "READ_CONTACTS", "RECORD_AUDIO", "BODY_SENSORS", "SEND_SMS").map { "android.permission.$it" }
        val first = permissions.map(::time).sorted()[4]
        repeat(200) { permissions.forEach(::time) }
        val later = permissions.map(::time).sorted()[4]
        say("first check $first µs, later $later µs")
        assertTrue(later < first)
    }

    @Test fun scoped_storage_shows_our_own_files_only() {
        shell("touch /sdcard/Download/foreign-invoice.pdf")
        val resolver = context.contentResolver
        val values = ContentValues().apply { put(MediaStore.Downloads.DISPLAY_NAME, "our-invoice.pdf") }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)!!      // no permission needed
        try {
            resolver.openOutputStream(uri)!!.use { it.write(1) }
            val seen = File("/sdcard/Download").list()?.toList()
            say("in Download, we see $seen; the shell sees ${shell("ls /sdcard/Download").trim().lines()}")
            assertTrue("our-invoice.pdf" in seen!!)
            assertFalse("foreign-invoice.pdf" in seen)
        } finally {
            resolver.delete(uri, null, null)
            shell("rm /sdcard/Download/foreign-invoice.pdf")
        }
    }
}
