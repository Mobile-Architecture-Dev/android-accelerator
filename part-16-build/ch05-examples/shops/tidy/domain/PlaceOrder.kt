package shop.domain

interface OrderRepository {
    fun save(id: String)
}

class PlaceOrderUseCase(private val orders: OrderRepository) {
    operator fun invoke(id: String) = orders.save(id)
}
