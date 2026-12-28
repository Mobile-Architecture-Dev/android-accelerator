package com.androidaccelerator.p01.ch02.bus

import com.androidaccelerator.p01.ch02.bus.legacy.LegacyEventBus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** What the old bus does today, including the crash you're here to make impossible. */
class LegacyBehaviorTest {
    @Test
    fun `a handler for every event works`() {
        val names = mutableListOf<String>()
        val bus = LegacyEventBus()
        bus.subscribe<AppEvent> { names += it.name }
        bus.publish(ScreenViewed("cart"))
        bus.publish(OrderPaid("7", 500))
        assertEquals(listOf("screen_viewed", "order_paid"), names)
    }

    @Test
    fun `a handler for one event type crashes on all the others`() {
        val paid = mutableListOf<Long>()
        val bus = LegacyEventBus()
        bus.subscribe<OrderPaid> { paid += it.minorUnits }
        bus.publish(OrderPaid("7", 500))
        assertFailsWith<ClassCastException> { bus.publish(ScreenViewed("cart")) }
    }
}
