package shop.domain

import shop.data.SqlOrders // The kernel imports the edge.

class PlaceOrder(private val orders: SqlOrders) {
    operator fun invoke(id: String) = orders.save(id)
}
