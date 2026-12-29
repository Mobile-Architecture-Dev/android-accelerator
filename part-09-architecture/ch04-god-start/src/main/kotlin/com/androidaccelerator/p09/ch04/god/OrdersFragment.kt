package com.androidaccelerator.p09.ch04.god

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import org.json.JSONArray

/** Loads, parses, stores, calculates, formats, and draws. Since 2016. Nobody dares to touch it. */
class OrdersFragment : Fragment() {
    private lateinit var orders: TextView
    private lateinit var message: TextView

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val context = requireContext()
        orders = TextView(context).apply { tag = "orders" }
        message = TextView(context).apply { tag = "message" }
        val refresh = Button(context).apply { tag = "refresh"; text = "Refresh"; setOnClickListener { load() } }
        return LinearLayout(context).apply { orientation = LinearLayout.VERTICAL; setPadding(48, 96, 48, 48); addView(refresh); addView(message); addView(orders) }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) { load() }

    private fun load() {
        orders.text = ""
        try {
            val json = MainActivity.server.ordersJson() // TODO "move to background later" (2017)
            requireContext().getSharedPreferences("orders", Context.MODE_PRIVATE).edit().putString("last", json).commit()
            val array = JSONArray(json)
            var text = ""
            for (i in 0 until array.length()) {
                val order = array.getJSONObject(i)
                val cents = order.getInt("cents")
                val state = if (order.getString("state") == "SHIPPED") "on its way" else if (order.getString("state") == "DELIVERED") "delivered" else "?"
                text += order.getString("item") + ", " + cents / 100 + "." + cents % 100 + " EUR, " + state + "\n"
            }
            orders.text = text
        } catch (e: Exception) {
            Toast.makeText(context, "Error", Toast.LENGTH_SHORT).show()
        }
    }
}
