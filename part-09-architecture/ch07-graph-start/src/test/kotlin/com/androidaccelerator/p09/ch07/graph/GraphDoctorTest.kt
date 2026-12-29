package com.androidaccelerator.p09.ch07.graph

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GraphDoctorTest {
    private val healthy = parse("""
        app -> cart-impl, cart-api, product, core
        product -> cart-api, core
        cart-impl -> cart-api, core
        cart-api =>  model
        core => model
        model
    """)

    @Test fun `1 reads arrows, thin and thick`() {
        assertEquals(setOf("cart-api", "core"), healthy.modules.getValue("product").map { it.to }.toSet())
        assertEquals(listOf(Edge("model", api = true)), healthy.modules.getValue("core"))
        assertEquals(emptyList(), healthy.modules.getValue("model"))
    }

    @Test fun `2 no circle, no diagnosis`() = assertNull(findCycle(healthy))

    @Test fun `3 finds the circle, and says who is in it`() {
        val sick = parse("a -> b\nb -> c\nc -> d\nd -> b")
        assertEquals(setOf("b", "c", "d"), findCycle(sick)!!.toSet())
    }

    @Test fun `4 two ways to the same module aren't a circle`() = assertNull(findCycle(parse("a -> b, c\nb -> d\nc -> d\nd")))

    @Test fun `5 whom does a change hit`() {
        assertEquals(setOf("cart-impl", "app"), affectedBy(healthy, "cart-impl"))
        assertEquals(setOf("cart-api", "cart-impl", "product", "app"), affectedBy(healthy, "cart-api"))
        assertEquals(6, affectedBy(healthy, "model").size)
    }

    @Test fun `6 api passes on, implementation doesn't`() {
        assertEquals(setOf("cart-api", "core", "model"), visibleFrom(healthy, "product"))
        assertEquals(setOf("b"), visibleFrom(parse("a -> b\nb -> c\nc"), "a"))
        assertEquals(setOf("b", "c", "d"), visibleFrom(parse("a -> b\nb => c\nc => d\nd"), "a"))
    }

    @Test fun `7 only the app may know an impl`() {
        val sick = parse("app -> cart-impl\nproduct -> cart-impl\ncart-impl")
        assertEquals(listOf("product -> cart-impl"), forbidden(sick)); assertEquals(emptyList(), forbidden(healthy))
    }

    @Test fun `8 more machines don't help against a long chain`() {
        val seconds = mapOf("app" to 10, "product" to 20, "cart-impl" to 30, "cart-api" to 2, "core" to 40, "model" to 5)
        assertEquals(85, buildSeconds(healthy, seconds)) // model 5, core 40, cart-impl 30, app 10
        assertEquals(107, seconds.values.sum())
    }
}
