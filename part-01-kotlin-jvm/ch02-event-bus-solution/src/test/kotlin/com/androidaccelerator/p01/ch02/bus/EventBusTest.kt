package com.androidaccelerator.p01.ch02.bus

import kotlin.test.Test
import kotlin.test.assertEquals

class EventBusTest {
    private val orders = EventBus<OrderEvent>()

    @Test
    fun `a source of order events is a source of app events`() {
        val names = mutableListOf<String>()
        fun logAll(source: EventSource<AppEvent>) { source.subscribe { names += it.name } }
        logAll(orders)                                          // compiles because of `out`
        orders.publish(OrderPlaced("7"))
        assertEquals(listOf("order_placed"), names)
    }

    @Test
    fun `a handler for every app event handles order events`() {
        val names = mutableListOf<String>()
        val logger = EventHandler<AppEvent> { names += it.name }
        orders.subscribe(logger)                                // compiles because of `in`
        orders.publish(OrderPaid("7", 500))
        assertEquals(listOf("order_paid"), names)
    }

    @Test
    fun `a sink for app events accepts order events only through its narrower type`() {
        val names = mutableListOf<String>()
        val app = EventBus<AppEvent>()
        app.subscribe { names += it.name }
        val checkout: EventSink<OrderEvent> = app               // checkout can't publish ScreenViewed
        checkout.publish(OrderPlaced("7"))
        assertEquals(listOf("order_placed"), names)
    }

    @Test
    fun `on delivers only the requested type`() {
        val app = EventBus<AppEvent>()
        val paid = mutableListOf<Long>()
        app.on<OrderPaid> { paid += it.minorUnits }
        app.publish(ScreenViewed("cart"))
        app.publish(OrderPlaced("7"))
        app.publish(OrderPaid("7", 500))
        assertEquals(listOf(500L), paid)
    }

    @Test
    fun `a cancelled subscription gets nothing, even when cancelled from a handler`() {
        val seen = mutableListOf<String>()
        lateinit var subscription: Subscription
        subscription = orders.on<OrderPlaced> { seen += it.orderId; subscription.cancel() }
        orders.publish(OrderPlaced("1"))
        orders.publish(OrderPlaced("2"))
        assertEquals(listOf("1"), seen)
    }
}
