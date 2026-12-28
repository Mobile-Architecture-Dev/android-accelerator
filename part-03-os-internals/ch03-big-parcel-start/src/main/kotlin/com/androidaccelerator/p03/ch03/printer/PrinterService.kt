package com.androidaccelerator.p03.ch03.printer

import android.app.Service
import android.content.Intent
import android.os.IBinder

class PrinterService : Service() {
    // Step 1: implement IPhotoPrinter.Stub, and return it here
    override fun onBind(intent: Intent): IBinder? = null
}
