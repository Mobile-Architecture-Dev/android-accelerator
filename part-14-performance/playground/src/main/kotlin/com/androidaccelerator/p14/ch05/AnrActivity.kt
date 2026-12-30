package com.androidaccelerator.p14.ch05

import android.app.Activity
import android.app.ActivityManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.StrictMode
import android.util.Log
import android.widget.Button
import com.androidaccelerator.p14.ch06.lastExits
import java.io.File
import kotlin.concurrent.thread

/** `--es how sleep|lock|deadlock|disk|busy`. Then tap the button, and tap it again. */
class AnrActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val how = intent.getStringExtra("how")
        if (how == "strict") watchOut()
        if (how == "read") lastExits(this).forEach { Log.i("Exits", it) }
        if (Build.VERSION.SDK_INT >= 37) listenForWarnings()
        setContentView(Button(this).apply { text = "Tap me: $how"; setOnClickListener { freeze(how) } })
    }

    private fun freeze(how: String?) {
        when (how) {
            "sleep" -> Thread.sleep(60_000)
            "lock" -> Database.readWhileSomebodySaves()
            "deadlock" -> Bank.transferBothWays()
            "disk", "strict" -> readTheDisk()
            "busy" -> { var x = 0.0; while (x >= 0) x += Math.sqrt(x + 1) }
        }
    }

    private fun readTheDisk() {
        val file = File(cacheDir, "note.txt")
        file.writeText("hello")
        check(file.readText() == "hello")
    }

    /** Android 17 and newer: a warning while the clock is still ticking. "Best effort", so don't rely on it. */
    @androidx.annotation.RequiresApi(37)
    private fun listenForWarnings() {
        getSystemService(ActivityManager::class.java).registerAnrWarningListener(warnings) {
            Log.w("AnrWarning", "type ${it.anrType}: ${it.consumedMillis} of ${it.timeoutMillis} ms, ${it.description}")
        }
    }

    private companion object { val warnings = java.util.concurrent.Executors.newSingleThreadExecutor()!! }
}

object Database {
    private val lock = Any()

    fun readWhileSomebodySaves() {
        thread(name = "sync-worker") { synchronized(lock) { uploadEverything() } }
        Thread.sleep(200)
        synchronized(lock) { Log.i("Anr", "read") }   // 👈 the main thread waits for the upload
    }

    private fun uploadEverything() = Thread.sleep(60_000)
}

object Bank {
    private val alice = Any()
    private val bob = Any()

    fun transferBothWays() {
        thread(name = "payout") { synchronized(bob) { Thread.sleep(200); synchronized(alice) { Log.i("Anr", "b to a") } } }
        synchronized(alice) { Thread.sleep(200); synchronized(bob) { Log.i("Anr", "a to b") } }
    }
}

class SlowReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) = Thread.sleep(120_000)
}

/** For debug builds: tells you about slow things before they're an ANR. */
fun watchOut() {
    StrictMode.setThreadPolicy(
        StrictMode.ThreadPolicy.Builder().detectDiskReads().detectDiskWrites().detectNetwork().detectCustomSlowCalls()
            .penaltyLog().build(),
    )
    StrictMode.setVmPolicy(StrictMode.VmPolicy.Builder().detectActivityLeaks().detectLeakedClosableObjects().penaltyLog().build())
}
