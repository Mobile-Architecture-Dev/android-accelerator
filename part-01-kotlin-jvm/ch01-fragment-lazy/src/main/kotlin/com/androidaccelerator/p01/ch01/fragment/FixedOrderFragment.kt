package com.androidaccelerator.p01.ch01.fragment

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment

class FixedOrderFragment : Fragment(R.layout.fragment_order) {
    // ✅ Do: look the view up each time a new view is created
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        view.findViewById<TextView>(R.id.title).text = "Order"
    }
}
