package com.androidaccelerator.p03.ch08.doorman

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import android.util.Log
import android.widget.TextView
import java.util.concurrent.Executors

/** Hands the card to the stranger, and shows what happens. */
class MainActivity : Activity() {
    private val worker = Executors.newSingleThreadExecutor()
    private val card by lazy { LoyaltyCard(Doorman(AndroidBuilding(this), friends = emptyMap()), worker) { 1200 } }

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName, service: IBinder) {
            Thread {
                val answer = IStranger.Stub.asInterface(service).askForPoints(card)
                Log.i("Doorman", answer)
                runOnUiThread { setContentView(TextView(this@MainActivity).apply { text = answer; setPadding(48, 200, 48, 48) }) }
            }.start()
        }
        override fun onServiceDisconnected(name: ComponentName) {}
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bindService(Intent(this, StrangerService::class.java), connection, Context.BIND_AUTO_CREATE)
    }

    override fun onDestroy() {
        unbindService(connection)
        worker.shutdown()
        super.onDestroy()
    }
}
