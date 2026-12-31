package com.androidaccelerator.p17.ch05.switchboard

/** An event as the feature teams see it: a type for each, no loose text. */
sealed interface ShopEvent {
    data class ProductOpened(val productId: String, val from: Source) : ShopEvent
    data class OrderPlaced(val orderId: String, val cents: Long) : ShopEvent
    data class Exposed(val experiment: String, val variant: String) : ShopEvent
    enum class Source { SEARCH, HOME, PUSH }
}

/** An event on its way. [id] stays the same for each attempt, so that the receiver can recognize doubles. */
data class Envelope(val id: String, val event: ShopEvent)

/** One vendor. Returns false if it didn't work, for example without a network. */
interface Sink { val name: String; fun send(batch: List<Envelope>): Boolean }

/** Survives the end of the process. One list per sink. */
interface Disk { val waiting: MutableMap<String, List<Envelope>> }

interface Switchboard {
    fun track(event: ShopEvent)
    fun flush()
    fun onConsent(granted: Boolean)
}

const val BATCH = 20
const val MAX_WAITING = 500
