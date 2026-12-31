package com.androidaccelerator.p17.ch04.museum

enum class Status { PLACED, PARTLY_SHIPPED, SHIPPED, DELIVERED }

/** How the server sees an order today. Amounts in the smallest unit: 1250 cents, or 1250 yen. */
data class Order(val id: String, val amount: Long, val currency: String, val decimals: Int, val status: Status, val parcels: List<String>)

/** What the app sends along with each request. Null: the header is missing. */
data class Client(val version: Int?)

data class Reply(val code: Int, val body: String, val headers: Map<String, String> = emptyMap())

/** Older versions aren't served any more. */
const val OLDEST_SERVED = 30
/** Below this, there's a note that the end is near. */
const val SUNSET_BELOW = 40
const val SUNSET = "Tue, 01 Jun 2027 00:00:00 GMT"

fun interface Desk { fun answer(order: Order, client: Client): Reply }
