package com.androidaccelerator.p04.ch05.night

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
class NightShiftTest {
    private val app: Context = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext

    /** The system calls the last receiver when all others are done. So we see what's finished at that moment. */
    private fun send(id: String?): List<String>? {
        val done = CountDownLatch(1); var then: List<String>? = null
        val last = object : BroadcastReceiver() { override fun onReceive(c: Context, i: Intent) { then = Orders.saved.toList(); done.countDown() } }
        app.sendOrderedBroadcast(Intent(app, OrderReceiver::class.java).putExtra("id", id), null, last, null, 0, null, null)
        done.await(5, TimeUnit.SECONDS)
        return then
    }

    @Test fun partA_theOrderIsSavedBeforeTheReceiverIsDone() {
        val saved = send("A-17")
        assertTrue("saved when the broadcast was done: $saved", saved.orEmpty().contains("A-17"))
    }

    @Test fun partA_aBadOrderDoesNotBlockTheKitchen() {
        assertNotNull("the broadcast never ended", send(null))
        assertTrue(send("A-18").orEmpty().contains("A-18"))
    }

    @Suppress("DEPRECATION")
    @Test fun partB_shareAContentUriWithAGrant() {
        val intent = Receipts.share(app, Receipts.file(app, "7"))
        val uri = intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)!!
        assertEquals("content", uri.scheme)
        assertTrue("without the flag, the other app gets a SecurityException", intent.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
        assertEquals(uri, intent.clipData?.getItemAt(0)?.uri)
        app.contentResolver.openInputStream(uri)!!.use { assertEquals("Receipt 7", it.reader().readText()) }
    }

    @Test fun partB_theTokenStaysAtHome() {
        val token = File(app.filesDir, "token.txt").apply { writeText("secret") }
        assertNull("the token has a URI", runCatching { Receipts.uri(app, token) }.getOrNull())
    }

    @Test fun partC_oneProviderInTheRightOrderAndNoMap() {
        val providers = app.packageManager.getPackageInfo(app.packageName, PackageManager.GET_PROVIDERS).providers!!.map { it.name }
        assertEquals("$providers", 2, providers.size)
        assertEquals(listOf("Crash", "Analytics"), Sdk.started.take(2))
        assertTrue("the map started without a map", "MapSdk" !in Sdk.started)
        openMap(app)
        assertEquals("MapSdk", Sdk.started.last())
    }
}
