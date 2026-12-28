package com.androidaccelerator.p02.ch01.s7_parallel

import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

data class Home(val user: String, val offers: List<String>)

interface ShopApi {
    suspend fun user(): String
    suspend fun offers(): List<String>
    suspend fun price(item: String): Int
}

class ShopHome(private val api: ShopApi) {
    /** 300 ms + 400 ms = 700 ms. */
    suspend fun sequential(): Home {
        val user = api.user()
        val offers = api.offers()
        return Home(user, offers)
    }

    /** As long as the slowest one: 400 ms. */
    suspend fun parallel(): Home = coroutineScope {
        val user = async { api.user() }
        val offers = async { api.offers() }
        Home(user.await(), offers.await())
    }

    /** Looks parallel, but each `await()` comes before the next `async`: 700 ms. */
    suspend fun fakeParallel(): Home = coroutineScope {
        val user = async { api.user() }.await()
        val offers = async { api.offers() }.await()
        Home(user, offers)
    }

    /** One coroutine per item. The results keep the order of the list. */
    suspend fun prices(items: List<String>): List<Int> = coroutineScope {
        items.map { item -> async { api.price(item) } }.awaitAll()
    }

    /** `LAZY` starts at `await()`, so this is sequential again: 700 ms. */
    suspend fun lazy(): Home = coroutineScope {
        val user = async(start = CoroutineStart.LAZY) { api.user() }
        val offers = async(start = CoroutineStart.LAZY) { api.offers() }
        Home(user.await(), offers.await())
    }

    /** Never returns for guests: the scope waits for a child that nobody has started. */
    suspend fun greeting(isGuest: Boolean): String = coroutineScope {
        val user = async(start = CoroutineStart.LAZY) { api.user() }
        if (isGuest) "Hello!" else "Hello, ${user.await()}!"
    }
}
