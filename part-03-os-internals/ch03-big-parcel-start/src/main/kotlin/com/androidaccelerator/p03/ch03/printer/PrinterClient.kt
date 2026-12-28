package com.androidaccelerator.p03.ch03.printer

import android.content.Context

/** Call the print methods on a background thread. */
class PrinterClient(private val context: Context) {
    /** Binds the service. [onReady] is called each time the printer is there, also after a restart. */
    fun connect(onReady: () -> Unit): Unit = TODO("Step 1")

    fun disconnect(): Unit = TODO("Step 1")

    fun printerPid(): Int = TODO("Step 1")

    /** Sends the photo as a byte[]. Never throws: every problem is a [PrintResult]. */
    fun print(photo: ByteArray): PrintResult = TODO("Step 2")

    /** For photos of any size. */
    fun printBig(photo: ByteArray): PrintResult = TODO("Step 3")

    fun catchFire(): Unit = TODO("Step 4")
}
