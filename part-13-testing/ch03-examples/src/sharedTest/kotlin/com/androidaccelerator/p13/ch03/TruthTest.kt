package com.androidaccelerator.p13.ch03

import android.Manifest.permission.ACCESS_FINE_LOCATION
import android.app.Activity
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.location.LocationManager
import android.os.Build
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.webkit.WebView
import android.widget.TextView
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import org.junit.Test
import org.junit.runner.RunWith

/** Asks the same questions on the JVM and on a device, and only prints the answers. Compare them. */
@RunWith(AndroidJUnit4::class)
open class TruthTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private fun ask(question: String, answer: () -> Any?) {
        val text = runCatching { answer() }.fold({ it.toString() }, { it.cause?.takeIf { _ -> it is RuntimeException && it !is SecurityException && it !is IllegalArgumentException }?.javaClass?.simpleName ?: it.javaClass.simpleName })
        println("TRUTH $question: $text")
    }

    private fun onMain(block: (Activity) -> Any?): Any? {
        var result: Result<Any?>? = null
        ActivityScenario.launch(TeaActivity::class.java).use { s -> s.onActivity { result = runCatching { block(it) } } }
        return result!!.getOrThrow()
    }

    @Test fun compare() {
        ask("which phone") { "${Build.MANUFACTURER} ${Build.MODEL}" }
        ask("network on the main thread") {
            val server = ServerSocket(0)
            onMain { Socket().use { s -> s.connect(InetSocketAddress("127.0.0.1", server.localPort), 1_000); "allowed" } }
        }
        ask("a view from another thread") {
            val view = TextView(context).apply { text = "Before" }
            ActivityScenario.launch(TeaActivity::class.java).use { s ->
                s.onActivity { it.setContentView(view, ViewGroup.LayoutParams(WRAP_CONTENT, WRAP_CONTENT)) }
                InstrumentationRegistry.getInstrumentation().waitForIdleSync()
                val attempt = runCatching { view.text = "A much longer text" } // the test has a thread of its own
                attempt.exceptionOrNull()?.javaClass?.simpleName ?: "allowed"
            }
        }
        ask("location without a permission") {
            check(context.checkSelfPermission(ACCESS_FINE_LOCATION) != 0)
            @Suppress("MissingPermission")
            context.getSystemService(LocationManager::class.java).getLastKnownLocation(LocationManager.GPS_PROVIDER) ?: "null, but no exception"
        }
        ask("pending intent without a mutability flag") {
            @Suppress("UnspecifiedImmutableFlag")
            PendingIntent.getActivity(context, 0, Intent(context, TeaActivity::class.java), 0).let { "allowed" }
        }
        ask("a red pixel") {
            val bitmap = Bitmap.createBitmap(10, 10, Bitmap.Config.ARGB_8888)
            Canvas(bitmap).drawRect(0f, 0f, 10f, 10f, Paint().apply { color = Color.RED })
            if (bitmap.getPixel(5, 5) == Color.RED) "red" else "not red"
        }
        ask("width of a text, in pixels") { Paint().apply { textSize = 40f }.measureText("Your tea is ready") }
        ask("1 + 1 in a WebView") {
            val done = CountDownLatch(1)
            var answer: String? = null
            ActivityScenario.launch(TeaActivity::class.java).use { s ->
                s.onActivity { a -> WebView(a).apply { settings.javaScriptEnabled = true; evaluateJavascript("1 + 1") { answer = it; done.countDown() } } }
                done.await(5, TimeUnit.SECONDS)
            }
            answer ?: "no answer"
        }
    }
}
