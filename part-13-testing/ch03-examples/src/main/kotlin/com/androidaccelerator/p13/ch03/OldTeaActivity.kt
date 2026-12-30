package com.androidaccelerator.p13.ch03

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.test.espresso.idling.CountingIdlingResource
import java.util.concurrent.Executors

/** The kettle reports when it's busy. In the released app, nobody listens. */
object KettleWatch {
    val resource = CountingIdlingResource("kettle")
}

/** Tea with Views and a thread, as in 2016. */
class OldTeaActivity : Activity() {
    private val kitchen = Executors.newSingleThreadExecutor()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val status = TextView(this).apply { id = STATUS; text = "No tea yet" }
        val brew = Button(this).apply { id = BREW; text = "Brew" }
        brew.setOnClickListener {
            status.text = "Brewing"
            KettleWatch.resource.increment()
            kitchen.execute {
                Thread.sleep(1_000)
                runOnUiThread {
                    status.text = "Your tea is ready"
                    KettleWatch.resource.decrement() // 👈 after the text, not before
                }
            }
        }
        setContentView(LinearLayout(this).apply { setPadding(100, 200, 100, 0); addView(status); addView(brew) })
    }

    override fun onDestroy() {
        kitchen.shutdown()
        super.onDestroy()
    }

    companion object {
        const val STATUS = 1001
        const val BREW = 1002
    }
}
