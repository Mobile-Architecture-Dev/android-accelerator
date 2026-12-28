package com.androidaccelerator.p01.ch01.fragment

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment

class BuggyOrderFragment : Fragment(R.layout.fragment_order) {
    // ❌ Don't: remembers the FIRST view forever
    private val title by lazy { requireView().findViewById<TextView>(R.id.title) }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        title.text = "Order"
    }
}
