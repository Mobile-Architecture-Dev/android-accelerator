package com.androidaccelerator.p02.ch01.dashboard

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext

class DashboardLoader(private val sdk: ShopSdk, private val io: CoroutineDispatcher) {
    suspend fun load(): Dashboard = withContext(io) {
        val userName = async { sdk.userName() }
        val products = async { loadProducts() }
        Dashboard(userName.await(), products.await())
    }

    private suspend fun loadProducts(): List<String> = coroutineScope {
        sdk.orders()
            .map { order -> async { sdk.productName(order.productId) } }
            .awaitAll()
    }
}
