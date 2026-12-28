package com.androidaccelerator.p03.ch03.printer

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.os.Process
import android.os.SharedMemory

class PrinterService : Service() {
    private val printer = object : IPhotoPrinter.Stub() {
        override fun pid(): Int = Process.myPid()
        override fun print(photo: ByteArray): Long = checksum(photo)

        override fun printShared(photo: SharedMemory): Long = photo.use { memory ->
            val pixels = memory.mapReadOnly()
            try {
                checksum(ByteArray(memory.size).also { pixels.get(it) })
            } finally {
                SharedMemory.unmap(pixels)
            }
        }

        override fun catchFire() = Process.killProcess(Process.myPid())
    }

    override fun onBind(intent: Intent): IBinder = printer
}
