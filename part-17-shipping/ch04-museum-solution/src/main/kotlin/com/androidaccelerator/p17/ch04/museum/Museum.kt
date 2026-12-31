package com.androidaccelerator.p17.ch04.museum

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Three apps from the past. They're installed on phones, so nobody can repair them any more.
 * Please don't touch the exhibits.
 */
object Museum {
    /** 2024. Strict: a field that it doesn't know makes it crash. */
    object App30 {
        enum class Status { PLACED, SHIPPED, DELIVERED }
        @Serializable data class Order(val id: String, val total: Double, val status: Status)
        fun show(body: String): String = Json.decodeFromString<Order>(body).let { "${it.id}: ${it.total}, ${it.status}" }
    }

    /** 2025. Ignores new fields. But a status that it doesn't know makes it crash. */
    object App40 {
        enum class Status { PLACED, SHIPPED, DELIVERED }
        @Serializable data class Order(val id: String, val amount: Long, val currency: String, val status: Status)
        private val json = Json { ignoreUnknownKeys = true }
        fun show(body: String): String = json.decodeFromString<Order>(body).let { "${it.id}: ${it.amount} ${it.currency}, ${it.status}" }
    }

    /** 2026. It has learned: an unknown status is shown as "see details". */
    object App50 {
        enum class Status { UNKNOWN, PLACED, PARTLY_SHIPPED, SHIPPED, DELIVERED }
        @Serializable data class Order(
            val id: String, val amount: Long, val currency: String, val status: Status = Status.UNKNOWN, val parcels: List<String> = emptyList(),
        )
        private val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }
        fun show(body: String): String =
            json.decodeFromString<Order>(body).let { "${it.id}: ${it.amount} ${it.currency}, ${it.status}, ${it.parcels.size} parcels" }
    }
}
