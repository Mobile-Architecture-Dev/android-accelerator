package com.androidaccelerator.p17.ch04.museum

import kotlinx.serialization.json.*

class MyDesk : Desk {
    override fun answer(order: Order, client: Client): Reply = Reply(200, buildJsonObject {
        put("id", order.id)
        put("amount", order.amount)
        put("currency", order.currency)
        put("status", order.status.name)
        putJsonArray("parcels") { order.parcels.forEach { add(it) } }
    }.toString())
}
