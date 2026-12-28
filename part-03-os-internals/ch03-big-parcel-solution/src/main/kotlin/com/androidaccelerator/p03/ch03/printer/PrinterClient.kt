package com.androidaccelerator.p03.ch03.printer

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.DeadObjectException
import android.os.IBinder
import android.os.SharedMemory
import android.os.TransactionTooLargeException
import android.system.OsConstants.PROT_READ

/** Call the print methods on a background thread. */
class PrinterClient(private val context: Context) {
    @Volatile private var printer: IPhotoPrinter? = null
    private var onReady: () -> Unit = {}

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName, service: IBinder) {
            printer = IPhotoPrinter.Stub.asInterface(service)
            onReady()
        }

        override fun onServiceDisconnected(name: ComponentName) {
            printer = null                       // Android starts it again, and calls onServiceConnected
        }
    }

    /** Binds the service. [onReady] is called each time the printer is there, also after a restart. */
    fun connect(onReady: () -> Unit) {
        this.onReady = onReady
        context.bindService(Intent(context, PrinterService::class.java), connection, Context.BIND_AUTO_CREATE)
    }

    fun disconnect() = context.unbindService(connection)

    fun printerPid(): Int = checkNotNull(printer).pid()

    /** Sends the photo as a byte[]. Never throws: every problem is a [PrintResult]. */
    fun print(photo: ByteArray): PrintResult = ask { it.print(photo) }

    /** For photos of any size. */
    fun printBig(photo: ByteArray): PrintResult = SharedMemory.create("photo", photo.size).use { memory ->
        val pixels = memory.mapReadWrite()
        pixels.put(photo)
        SharedMemory.unmap(pixels)
        memory.setProtect(PROT_READ)             // the printer may look, but not paint
        ask { it.printShared(memory) }
    }

    fun catchFire() { printer?.catchFire() }

    private fun ask(call: (IPhotoPrinter) -> Long): PrintResult = try {
        printer?.let { PrintResult.Printed(call(it)) } ?: PrintResult.PrinterGone
    } catch (e: TransactionTooLargeException) {
        PrintResult.TooLarge
    } catch (e: DeadObjectException) {
        PrintResult.PrinterGone
    }
}
