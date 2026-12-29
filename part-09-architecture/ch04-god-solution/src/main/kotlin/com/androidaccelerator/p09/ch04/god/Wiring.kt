package com.androidaccelerator.p09.ch04.god

import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.androidaccelerator.p09.ch04.god.data.OrdersRepository
import com.androidaccelerator.p09.ch04.god.ui.OrdersViewModel

/** The only place that knows everyone. A DI framework writes this file for you (→ 9.6). */
val ordersFactory = viewModelFactory {
    initializer { OrdersViewModel(OrdersRepository({ MainActivity.server.ordersJson() })) }
}
