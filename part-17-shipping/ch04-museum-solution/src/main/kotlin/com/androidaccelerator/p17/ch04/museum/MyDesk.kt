package com.androidaccelerator.p17.ch04.museum

import kotlinx.serialization.json.*

class MyDesk : Desk {
    override fun answer(order: Order, client: Client): Reply {
        val version = client.version ?: OLDEST_SERVED // Who doesn't say anything is treated like the oldest one.
        if (version < OLDEST_SERVED) return Reply(426, """{"error":"update_required"}""")
        val body = if (version < 40) before40(order) else today(order, version)
        val headers = if (version < SUNSET_BELOW) mapOf("Sunset" to SUNSET) else emptyMap()
        return Reply(200, body.toString(), headers)
    }

    private fun today(order: Order, version: Int) = buildJsonObject {
        put("id", order.id)
        put("amount", order.amount)
        put("currency", order.currency)
        put("status", if (version < 50) order.status.before50() else order.status.name)
        putJsonArray("parcels") { order.parcels.forEach { add(it) } }
    }

    /** Can be deleted when nobody below 40 is left. That's why it's in one place. */
    private fun before40(order: Order) = buildJsonObject {
        put("id", order.id)
        put("total", order.amount.toBigDecimal().movePointLeft(order.decimals))
        put("status", order.status.before50())
    }

    /** The old apps know three words. We choose the one that promises less. */
    private fun Status.before50() = if (this == Status.PARTLY_SHIPPED) Status.PLACED.name else name
}
