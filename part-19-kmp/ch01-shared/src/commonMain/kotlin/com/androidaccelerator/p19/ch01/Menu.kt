package com.androidaccelerator.p19.ch01

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

data class Dish(val id: String, val name: String, val price: Cents)

@Serializable
internal data class DishDto(val id: String, val name: String, val priceCents: Long, val offPercent: Int = 0)

internal fun DishDto.toDish() = Dish(id, name, Cents(priceCents).minusPercent(offPercent))

/** The engine comes from outside: OkHttp on Android, Darwin on iOS, a fake one in tests. */
class MenuApi(engine: HttpClientEngine, private val baseUrl: String) {
    private val client = HttpClient(engine) {
        expectSuccess = true
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
    }

    suspend fun menu(): List<Dish> = client.get("$baseUrl/menu").body<List<DishDto>>().map { it.toDish() }
}

interface MenuStore {
    val dishes: Flow<List<Dish>>
    suspend fun replaceAll(dishes: List<Dish>)
}

class InMemoryMenuStore : MenuStore {
    override val dishes = MutableStateFlow<List<Dish>>(emptyList())
    override suspend fun replaceAll(dishes: List<Dish>) { this.dishes.value = dishes }
}

/** Offline first: the screen reads the store, and only the store. */
class MenuRepository(private val api: MenuApi, private val store: MenuStore) {
    val dishes: Flow<List<Dish>> = store.dishes

    /** Returns false if the network failed. The old menu stays. */
    suspend fun refresh(): Boolean = try {
        store.replaceAll(api.menu())
        true
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        false
    }
}
