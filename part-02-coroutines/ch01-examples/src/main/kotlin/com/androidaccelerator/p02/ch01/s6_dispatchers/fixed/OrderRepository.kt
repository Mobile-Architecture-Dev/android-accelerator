package com.androidaccelerator.p02.ch01.s6_dispatchers.fixed

import com.androidaccelerator.p02.ch01.s6_dispatchers.Order
import com.androidaccelerator.p02.ch01.s6_dispatchers.OrderDao
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class OrderRepository(private val dao: OrderDao, private val io: CoroutineDispatcher) {
    suspend fun save(order: Order) = withContext(io) { dao.insert(order) }
}
