package com.androidaccelerator.p09.ch04.god.data

import com.androidaccelerator.p09.ch04.god.OrderServer
import com.androidaccelerator.p09.ch04.god.domain.Order
import com.androidaccelerator.p09.ch04.god.domain.OrderState
import java.io.IOException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

class OrdersRepository(private val server: OrderServer, private val io: CoroutineDispatcher = Dispatchers.IO) {
    private val _orders = MutableStateFlow<List<Order>>(emptyList())
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    /** @return false if there's no network. The orders from before stay where they are. */
    suspend fun refresh(): Boolean = try {
        _orders.value = withContext(io) { parseOrders(server.ordersJson()) }
        true
    } catch (e: IOException) { false }
}

internal fun parseOrders(json: String): List<Order> {
    val array = JSONArray(json)
    return (0 until array.length()).mapNotNull { i ->
        try { array.getJSONObject(i).toOrder() } catch (e: JSONException) { null } // 👈 a real app would report this one
    }
}

private fun JSONObject.toOrder() = Order(
    id = getInt("id"),
    item = getString("item"),
    cents = getInt("cents"),
    state = when (optString("state")) { "SHIPPED" -> OrderState.OnItsWay; "DELIVERED" -> OrderState.Delivered; else -> OrderState.Unknown },
)
