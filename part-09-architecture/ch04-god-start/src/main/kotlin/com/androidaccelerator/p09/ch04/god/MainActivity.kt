package com.androidaccelerator.p09.ch04.god

import android.os.Bundle
import android.view.View
import androidx.fragment.app.FragmentActivity

/** Blocks until the answer is here, like a real network call. */
fun interface OrderServer { fun ordersJson(): String }

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val frame = android.widget.FrameLayout(this).apply { id = FRAME }
        setContentView(frame)
        if (savedInstanceState == null) supportFragmentManager.beginTransaction().add(FRAME, OrdersFragment()).commitNow()
    }

    companion object {
        private val FRAME = View.generateViewId()

        /** The tests put a server of their own in here. In 9.6, this becomes dependency injection. */
        var server = OrderServer {
            Thread.sleep(1_500)
            """[{"id":1,"item":"Lamp","cents":4905,"state":"SHIPPED"},{"id":2,"item":"Rug","cents":12000,"state":"DELIVERED"}]"""
        }
    }
}
