package com.androidaccelerator.p10.ch01

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** One page. The cursor is opaque: the app sends it back and never looks inside. */
@Serializable
data class Page<T>(val items: List<T>, val nextCursor: String? = null)

@Serializable
data class Parcel(
    val id: String,
    val status: String,           // 👈 a String, not an enum: next year there's a new one
    val weightGrams: Int? = null, // added in 2025, so old answers don't have it
)

val tolerantJson = Json { ignoreUnknownKeys = true }

enum class ParcelState { WAITING, ON_THE_WAY, DELIVERED, UNKNOWN }

/** The border: here a word from outside becomes a type from inside. */
fun Parcel.state(): ParcelState = when (status) {
    "waiting" -> ParcelState.WAITING
    "on_the_way" -> ParcelState.ON_THE_WAY
    "delivered" -> ParcelState.DELIVERED
    else -> ParcelState.UNKNOWN // 👈 "in_drone" from the year 2028 lands here, and the app lives
}
