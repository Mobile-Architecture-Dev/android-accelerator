package com.androidaccelerator.p04.ch05

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Process
import kotlin.concurrent.thread

/** Waits in the manifest for an implicit broadcast. It'll wait for a long time. */
class PriceReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) =
        Diary.write("PriceReceiver ${intent.action?.substringAfterLast('.')} context=${context.javaClass.simpleName}")
}

/** Blocks the Main Thread for as long as you want. */
class SlowReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Diary.write("SlowReceiver begins")
        Thread.sleep(intent.getLongExtra("ms", 1_000))
        Diary.write("SlowReceiver ends")
    }
}

/** Leaves onReceive() at once, works on another thread, and says when it's done. */
class AsyncReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        thread {
            try {
                Thread.sleep(intent.getLongExtra("ms", 300))
                Diary.write("AsyncReceiver worked on ${if (Thread.currentThread().name == "main") "main" else "another thread"}")
            } finally {
                if (!intent.getBooleanExtra("forget", false)) pending.finish()
            }
        }
        Diary.write("AsyncReceiver onReceive returned")
    }
}

/** The remote control for probe.sh. */
class Remote : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val what = intent.getStringExtra("do")
        val target = intent.getStringExtra("target")?.let { Intent().setClassName(context, "${context.packageName}.$it").putExtras(intent) }
        try {
            when (what) {
                "start" -> context.startService(target!!)
                "startForeground" -> context.startForegroundService(target!!)
                "broadcast" -> context.sendBroadcast(target!!.addFlags(intent.getIntExtra("flags", 0)))
                "die" -> Process.killProcess(Process.myPid())
            }
            Diary.write("$what ${intent.getStringExtra("target")}: allowed")
        } catch (e: Exception) {
            Diary.write("$what ${intent.getStringExtra("target")}: ${e.javaClass.simpleName}: ${e.message}")
        }
    }
}
