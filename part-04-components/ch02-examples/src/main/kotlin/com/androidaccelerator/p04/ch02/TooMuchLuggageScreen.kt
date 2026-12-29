package com.androidaccelerator.p04.ch02

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity

/** `am start … --ei kb 900` puts so many kilobytes into the saved state. Then press Home. */
class TooMuchLuggageScreen : ComponentActivity() {
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        val kb = intent.getIntExtra("kb", 1)
        outState.putByteArray("photo", ByteArray(kb * 1024))
        Log.i("Survival", "luggage: saving $kb KB")
    }
}
