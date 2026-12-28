package com.androidaccelerator.p02.ch01.s6_dispatchers.buggy

import com.androidaccelerator.p02.ch01.s6_dispatchers.Order
import com.androidaccelerator.p02.ch01.s6_dispatchers.OrderDao
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class OrderRepository(private val dao: OrderDao, private val io: CoroutineDispatcher) {
    suspend fun save(order: Order) {
        CoroutineScope(io).launch { dao.insert(order) }
    }
}
