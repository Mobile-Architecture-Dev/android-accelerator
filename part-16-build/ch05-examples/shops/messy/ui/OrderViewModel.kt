package shop.ui

// No import, and still a sin.
class OrderViewModel(private val orders: shop.data.SqlOrders) {
    fun onOrderClick() = orders.save("1")
}
