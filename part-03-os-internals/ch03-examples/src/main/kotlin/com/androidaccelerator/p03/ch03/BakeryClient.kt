package com.androidaccelerator.p03.ch03

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder

class BakeryClient(private val context: Context, private val onChange: (IBakery?) -> Unit) : ServiceConnection {
    fun connect(): Boolean =
        context.bindService(Intent(context, BakeryService::class.java), this, Context.BIND_AUTO_CREATE)

    fun disconnect() = context.unbindService(this)

    override fun onServiceConnected(name: ComponentName, service: IBinder) = onChange(IBakery.Stub.asInterface(service))
    override fun onServiceDisconnected(name: ComponentName) = onChange(null)   // the process died
}
