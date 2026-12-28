package com.androidaccelerator.p03.ch02

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import android.os.Parcel

/** Answers with a line about its own process. */
open class OtherService : Service() {
    override fun onBind(intent: Intent): IBinder = object : Binder() {
        override fun onTransact(code: Int, data: Parcel, reply: Parcel?, flags: Int): Boolean {
            reply?.writeString("${WhoAmI.parent()} ${android.os.Process.myUid()} ${Launch.steps.joinToString()}")
            return true
        }
    }
}

class IsolatedService : OtherService()
