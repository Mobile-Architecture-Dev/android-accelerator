package shop.data

import shop.domain.OrderRepository

internal class SqlOrderRepository : OrderRepository {
    override fun save(id: String) = Unit
}
