package com.androidaccelerator.p19.ch01

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MenuRepositoryTest {
    private val json = """[{"id":"1","name":"Soup","priceCents":2499,"offPercent":50,"chef":"Ada"}]"""
    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")

    @Test fun a_refresh_fills_the_store() = runTest {
        val engine = MockEngine { respond(json, headers = jsonHeaders) }
        val repository = MenuRepository(MenuApi(engine, "https://menu.test"), InMemoryMenuStore())
        assertTrue(repository.refresh())
        assertEquals(listOf(Dish("1", "Soup", Cents(1250))), repository.dishes.first())
    }

    @Test fun without_a_network_the_old_menu_stays() = runTest {
        val store = InMemoryMenuStore().apply { replaceAll(listOf(Dish("0", "Bread", Cents(300)))) }
        val engine = MockEngine { respondError(HttpStatusCode.ServiceUnavailable) }
        val repository = MenuRepository(MenuApi(engine, "https://menu.test"), store)
        assertFalse(repository.refresh())
        assertEquals("Bread", repository.dishes.first().single().name)
    }
}
