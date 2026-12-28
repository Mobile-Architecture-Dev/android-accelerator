package com.androidaccelerator.p03.ch03

import android.os.Handler
import android.os.Looper

/** onReady arrives on a Binder thread. This moves it to the main thread. */
class MainThreadCallback(private val show: (String) -> Unit) : IBakeryCallback.Stub() {
    private val main = Handler(Looper.getMainLooper())

    override fun onReady(cake: String) {
        main.post { show(cake) }
    }
}
