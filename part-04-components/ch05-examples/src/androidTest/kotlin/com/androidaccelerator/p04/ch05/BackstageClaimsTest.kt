package com.androidaccelerator.p04.ch05

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.ServiceConnection
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.content.FileProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
class BackstageClaimsTest {
    private val app: Context = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext
    private val notes = Uri.parse("content://${app.packageName}.notes/notes")

    private fun waitFor(text: String, ms: Long = 5_000): Boolean {
        val end = System.currentTimeMillis() + ms
        while (System.currentTimeMillis() < end) { if (Diary.lines.any { text in it }) return true; Thread.sleep(20) }
        return false
    }

    @Test fun providersComeBeforeTheApplication() {
        val start = Diary.lines.filter { it.startsWith("App") || it.startsWith("Sneaky") || it.startsWith("NotesProvider") }.take(6)
        assertEquals("Application.attachBaseContext", start.first())
        assertEquals("SneakyInitProvider.onCreate", start[1])      // the one with an initOrder
        assertEquals("Application.onCreate", start.last())
        assertTrue(start.indexOf("App Startup: Logger") < start.indexOf("App Startup: Tracker"))
    }

    @Test fun startedServiceRunsOnTheMainThreadAndCountsItsStarts() {
        val i = Intent(app, StartedService::class.java)
        app.startService(i.putExtra("file", "a")); app.startService(i.putExtra("file", "b"))
        assertTrue(waitFor("StartedService onStartCommand #2 b"))
        assertEquals(1, Diary.lines.count { it == "StartedService onCreate on main" })
        app.stopService(i)
        assertTrue(waitFor("StartedService onDestroy"))
    }

    @Test fun boundServiceEndsWithItsLastClient() {
        val connected = CountDownLatch(1); var player: PlayerService? = null
        val c = object : ServiceConnection {
            override fun onServiceConnected(n: ComponentName, b: IBinder) { player = (b as PlayerService.Remote).service; connected.countDown() }
            override fun onServiceDisconnected(n: ComponentName) = Unit
        }
        assertTrue(app.bindService(Intent(app, PlayerService::class.java), c, Context.BIND_AUTO_CREATE))
        assertTrue(connected.await(5, TimeUnit.SECONDS))
        player!!.play(); assertTrue(player!!.playing)
        app.unbindService(c)
        assertTrue(waitFor("Player onDestroy"))
    }

    @Test fun foregroundServiceWithTypeAndPermission() {
        app.startForegroundService(Intent(app, UploadService::class.java))
        assertTrue(waitFor("UploadService is in the foreground, type 1"))
        app.stopService(Intent(app, UploadService::class.java))
    }

    @Test fun foregroundServiceWithoutType() {
        app.startService(Intent(app, NoTypeService::class.java))
        assertTrue(waitFor("NoTypeService MissingForegroundServiceTypeException"))
    }

    @Test fun foregroundServiceWithoutPermissionOfItsType() {
        app.startService(Intent(app, NoPermissionService::class.java))
        assertTrue(waitFor("NoPermissionService SecurityException"))
    }

    @Test fun implicitBroadcastDoesNotReachTheManifest() {
        app.sendBroadcast(Intent("com.androidaccelerator.p04.ch05.PRICE_CHANGED"))
        assertFalse(waitFor("PriceReceiver PRICE_CHANGED", 2_000))
        app.sendBroadcast(Intent("com.androidaccelerator.p04.ch05.PRICE_CHANGED").setPackage(app.packageName))
        assertTrue(waitFor("PriceReceiver PRICE_CHANGED context=ReceiverRestrictedContext"))
    }

    @Test fun registeringNeedsAFlag() {
        val r = object : BroadcastReceiver() { override fun onReceive(c: Context, i: Intent) = Diary.write("registered got ${i.action}") }
        val e = assertThrows(SecurityException::class.java) { app.registerReceiver(r, IntentFilter("MINE")) }
        Diary.write("no flag: ${e.message}")
        app.registerReceiver(r, IntentFilter("MINE"), Context.RECEIVER_NOT_EXPORTED)
        app.sendBroadcast(Intent("MINE").setPackage(app.packageName))
        assertTrue(waitFor("registered got MINE"))
        app.unregisterReceiver(r)
        // For a system broadcast alone, no flag is needed.
        app.registerReceiver(r, IntentFilter(Intent.ACTION_BATTERY_CHANGED)); app.unregisterReceiver(r)
    }

    @Test fun goAsyncWorksOnAnotherThread() {
        app.sendBroadcast(Intent(app, AsyncReceiver::class.java))
        assertTrue(waitFor("AsyncReceiver worked on another thread"))
        assertTrue(Diary.lines.indexOf("AsyncReceiver onReceive returned") < Diary.lines.indexOf("AsyncReceiver worked on another thread"))
    }

    @Test fun providerAnswersAndTellsItsObservers() {
        val changed = CountDownLatch(1)
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) { override fun onChange(self: Boolean) = changed.countDown() }
        app.contentResolver.registerContentObserver(notes, true, observer)
        val uri = app.contentResolver.insert(notes, ContentValues().apply { put("text", "milk") })!!
        app.contentResolver.query(uri, null, null, null, null)!!.use { it.moveToFirst(); assertEquals("milk", it.getString(1)) }
        assertEquals("vnd.android.cursor.item/vnd.accelerator.note", app.contentResolver.getType(uri))
        assertTrue(changed.await(3, TimeUnit.SECONDS))
        app.contentResolver.unregisterContentObserver(observer)
    }

    @Test fun fileProviderHidesThePathAndKnowsItsLimits() {
        val receipt = File(app.filesDir, "receipts/7.txt").apply { parentFile!!.mkdirs(); writeText("total 12") }
        val uri = FileProvider.getUriForFile(app, "${app.packageName}.files", receipt)
        assertEquals("content://${app.packageName}.files/receipts/7.txt", uri.toString())
        app.contentResolver.openInputStream(uri)!!.use { assertEquals("total 12", it.reader().readText()) }
        val secret = File(app.filesDir, "token.txt").apply { writeText("secret") }
        assertThrows(IllegalArgumentException::class.java) { FileProvider.getUriForFile(app, "${app.packageName}.files", secret) }
    }
}
