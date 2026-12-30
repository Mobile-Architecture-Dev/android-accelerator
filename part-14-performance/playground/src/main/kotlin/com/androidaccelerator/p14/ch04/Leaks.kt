package com.androidaccelerator.p14.ch04

import android.app.Activity
import android.os.Bundle
import android.widget.TextView
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Lives as long as the process. */
object PriceTicker {
    private val listeners = mutableListOf<(Int) -> Unit>()
    fun listen(listener: (Int) -> Unit) { listeners += listener }
    fun stopListening(listener: (Int) -> Unit) { listeners -= listener }
}

/** Leaks itself in the way of your choice: `--es how listener|coroutine`. */
class LeakyActivity : Activity() {
    private lateinit var price: TextView

    @OptIn(DelicateCoroutinesApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        price = TextView(this).apply { text = "?" }
        setContentView(price)
        when (intent.getStringExtra("how")) {
            "listener" -> PriceTicker.listen { price.text = "$it" }                // 👈 never taken back
            "coroutine" -> GlobalScope.launch { delay(600_000); price.text = "!" } // 👈 outlives the screen
        }
        window.decorView.postDelayed({ finish() }, 500)
    }
}
