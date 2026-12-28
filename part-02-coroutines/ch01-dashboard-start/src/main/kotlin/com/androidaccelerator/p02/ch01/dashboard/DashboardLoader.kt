package com.androidaccelerator.p02.ch01.dashboard

import kotlinx.coroutines.CoroutineDispatcher

/**
 * Seven calls, one after the other, on the caller's thread.
 * In the app, that's the main thread.
 */
class DashboardLoader(private val sdk: ShopSdk, private val io: CoroutineDispatcher) {
    suspend fun load(): Dashboard {
        val userName = sdk.userName()
        val products = sdk.orders().map { sdk.productName(it.productId) }
        return Dashboard(userName, products)
    }
}
