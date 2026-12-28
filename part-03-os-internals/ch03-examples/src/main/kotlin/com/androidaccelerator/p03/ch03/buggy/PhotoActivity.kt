package com.androidaccelerator.p03.ch03.buggy

import android.app.Activity
import android.os.Bundle

class PhotoActivity : Activity() {
    private var photo = ByteArray(2_000_000)          // edited by the user, not saved yet

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putByteArray("photo", photo)
    }
}
