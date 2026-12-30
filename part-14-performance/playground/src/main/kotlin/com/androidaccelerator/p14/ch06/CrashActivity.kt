package com.androidaccelerator.p14.ch06

import android.app.Activity
import android.app.ActivityManager
import android.app.ApplicationExitInfo
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import java.io.File

/** `--es how kotlin|native|abort|read`. */
class CrashActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(TextView(this).apply { text = "Crash" })
        BlackBox.box.note("CrashActivity created")
        window.decorView.post {
            when (intent.getStringExtra("how")) {
                "kotlin" -> Checkout().pay(basket = emptyList())
                "native" -> Crumble.readPrice(0L)
                "abort" -> Crumble.giveUp()
                "read" -> {
                    BlackBox.box.pending().forEach { Log.i("BlackBox", it.readText()) }
                    lastExits(this).forEach { Log.i("Exits", it) }
                }
            }
        }
    }
}

class Checkout {
    fun pay(basket: List<Int>): Int = applyDiscount(basket)
    private fun applyDiscount(basket: List<Int>): Int = basket.sum() / basket.size
}

/** Two ways to die in C. The source is in `native/crumble.c`. */
object Crumble {
    init { System.loadLibrary("crumble") }
    external fun readPrice(address: Long): Int
    external fun giveUp()
}

/** The system's list of what happened to our processes. Also for deaths that no handler has seen. */
fun lastExits(context: Context): List<String> =
    context.getSystemService(ActivityManager::class.java).getHistoricalProcessExitReasons(null, 0, 5).map { exit ->
        // An ANR: the traces as text. A native crash: a tombstone as protobuf, since Android 12.
        val trace = exit.traceInputStream?.use { it.readBytes() }
        if (trace != null) File(context.getExternalFilesDir(null), "exit-${exit.timestamp}.${if (exit.reason == ApplicationExitInfo.REASON_CRASH_NATIVE) "pb" else "txt"}").writeBytes(trace)
        val anr = if (Build.VERSION.SDK_INT >= 37) exit.anrInfo else null
        "reason ${exit.reason} status ${exit.status} ${exit.processName}: ${exit.description} (trace: ${trace?.size ?: 0} bytes, anr: $anr)"
    }
