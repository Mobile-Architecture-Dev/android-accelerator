package com.androidaccelerator.p14.ch06

import android.content.Context
import android.os.Build
import android.os.SystemClock
import android.system.Os
import java.io.File
import java.util.concurrent.ConcurrentLinkedDeque

/** A tiny crash reporter: it writes a note while the app is dying, and somebody reads it after the next start. */
class BlackBox(private val folder: File, private val next: Thread.UncaughtExceptionHandler?) : Thread.UncaughtExceptionHandler {
    private val crumbs = ConcurrentLinkedDeque<String>()

    fun note(what: String) {
        crumbs += "${SystemClock.uptimeMillis()} $what"
        while (crumbs.size > 50) crumbs.pollFirst()
    }

    override fun uncaughtException(thread: Thread, error: Throwable) {
        try {
            val report = buildString {
                appendLine("${Build.MANUFACTURER} ${Build.MODEL}, API ${Build.VERSION.SDK_INT}, thread ${thread.name}")
                crumbs.forEach(::appendLine)
                append(error.stackTraceToString())
            }
            val draft = File(folder, "draft")
            draft.outputStream().use { it.write(report.toByteArray()); it.fd.sync() }
            Os.rename(draft.path, File(folder, "${System.currentTimeMillis()}.crash").path) // all or nothing
        } catch (_: Throwable) {
            // Whatever happens in here: the original crash is more important.
        } finally {
            next?.uncaughtException(thread, error) // 👈 the others want to know, too. The last one ends the process
        }
    }

    /** After the next start, on a background thread. */
    fun pending(): List<File> = folder.listFiles { f -> f.extension == "crash" }.orEmpty().sortedBy { it.name }

    companion object {
        fun install(context: Context): BlackBox {
            val folder = File(context.noBackupFilesDir, "crashes").apply { mkdirs() }
            return BlackBox(folder, Thread.getDefaultUncaughtExceptionHandler()).also { box = it; Thread.setDefaultUncaughtExceptionHandler(it) }
        }
        lateinit var box: BlackBox
    }
}
