package com.androidaccelerator.p02.ch08.s3_interop

import com.androidaccelerator.p02.ch08.s1_rx.Shop
import io.reactivex.rxjava3.core.Observable
import io.reactivex.rxjava3.core.Single
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.rx3.asFlow
import kotlinx.coroutines.rx3.asObservable
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.rx3.rxSingle

/** New code on top of the old API. */
class ShopClient(private val shop: Shop) {
    suspend fun product(id: String): String = shop.product(id).await()
    fun prices(id: String): Flow<Int> = shop.prices(id).asFlow()
}

/** Old callers on top of the new code. */
class RxShopClient(private val client: ShopClient) {
    fun product(id: String): Single<String> = rxSingle { client.product(id) }
    fun prices(id: String): Observable<Int> = client.prices(id).asObservable()
}
