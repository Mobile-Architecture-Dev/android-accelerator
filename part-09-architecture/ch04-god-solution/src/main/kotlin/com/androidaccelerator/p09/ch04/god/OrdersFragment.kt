package com.androidaccelerator.p09.ch04.god

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.androidaccelerator.p09.ch04.god.ui.OrdersViewModel
import kotlinx.coroutines.launch

class OrdersFragment : Fragment() {
    private val viewModel: OrdersViewModel by viewModels { ordersFactory }
    private lateinit var orders: TextView
    private lateinit var message: TextView

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val context = requireContext()
        orders = TextView(context).apply { tag = "orders" }
        message = TextView(context).apply { tag = "message" }
        val refresh = Button(context).apply { tag = "refresh"; text = "Refresh"; setOnClickListener { viewModel.refresh() } }
        return LinearLayout(context).apply { orientation = LinearLayout.VERTICAL; setPadding(48, 96, 48, 48); addView(refresh); addView(message); addView(orders) }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { orders.text = it.lines.joinToString("\n"); message.text = it.message }
            }
        }
    }
}
