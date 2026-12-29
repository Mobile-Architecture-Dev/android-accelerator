package com.androidaccelerator.p09.ch08

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.serialization.SerializationException

class ScaleTest {
    private val tomorrow = """{"schema":2,"blocks":[{"type":"headline","text":"Hi","color":"red"},{"type":"carousel","items":[1,2]},{"type":"offer","title":"Lamp","cents":4900,"open":"shop://lamp"}]}"""

    @Test fun `the page of tomorrow in the app of today`() {
        assertFailsWith<SerializationException> { strict.decodeFromString<Page>(tomorrow) }
        val page = lenient.decodeFromString<Page>(tomorrow)
        assertEquals(listOf(Headline("Hi"), Unknown("carousel"), Offer("Lamp", 4900, "shop://lamp")), page.blocks)
    }

    @Test fun `but a missing field takes the whole page with it`() {
        assertFailsWith<SerializationException> { lenient.decodeFromString<Page>("""{"schema":2,"blocks":[{"type":"headline","text":"Hi"},{"type":"offer","title":"Lamp"}]}""") }
    }

    private class App(override val id: String, override val minPlatform: Int = 1, val run: (PlatformServices) -> String) : MiniApp { override fun start(platform: PlatformServices) = run(platform) }

    @Test fun `a guest falls over, and the house stands`() {
        val log = mutableListOf<String>()
        val house = SuperApp(3) { id -> object : PlatformServices { override fun pay(cents: Int) = id == "taxi"; override fun log(event: String) { log += "$id: $event" } } }
        assertTrue(house.install(App("taxi") { if (it.pay(900)) "On its way" else "No" })); assertTrue(house.install(App("food") { error("no soup") }))
        assertFalse(house.install(App("future", minPlatform = 4) { "" }))
        assertEquals(listOf("On its way", "food is taking a break", "Not available"), listOf("taxi", "food", "future").map(house::open))
        assertEquals(listOf("food: crash no soup"), log)
    }

    @Test fun `the ratchet only turns one way`() {
        val baseline = setOf("CartScreen uses Gson", "Login uses Gson")
        assertTrue(ratchet(baseline, baseline).passes)
        assertEquals(setOf("Search uses Gson"), ratchet(baseline, baseline + "Search uses Gson").new)
        assertEquals(setOf("Login uses Gson"), ratchet(baseline, baseline - "Login uses Gson").fixed) // 👈 take it off the list, so that it can't return
    }
}
