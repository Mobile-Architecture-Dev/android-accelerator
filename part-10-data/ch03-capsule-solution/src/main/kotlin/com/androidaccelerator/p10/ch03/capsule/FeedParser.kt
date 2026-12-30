package com.androidaccelerator.p10.ch03.capsule

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonPrimitive

class FeedParser {
    private val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }

    @Serializable private class FeedDto(val cards: List<JsonElement> = emptyList()) // 👈 not decoded yet
    @Serializable private class SongDto(val id: String, val title: String, val mood: String = "")
    @Serializable private class ConcertDto(val id: String, val city: String, @SerialName("seats_left") val seatsLeft: Int? = null)
    @Serializable private class AnyDto(val id: String, @SerialName("fallback_text") val fallbackText: String = "")

    fun parse(text: String): Feed {
        val all = json.decodeFromString<FeedDto>(text).cards
        val cards = all.mapNotNull(::cardOrNull)
        return Feed(cards, dropped = all.size - cards.size)
    }

    private fun cardOrNull(element: JsonElement): Card? = try {
        when (((element as? JsonObject)?.get("type"))?.jsonPrimitive?.contentOrNull) {
            "song" -> json.decodeFromJsonElement<SongDto>(element).let { SongCard(it.id, it.title, mood(it.mood)) }
            "concert" -> json.decodeFromJsonElement<ConcertDto>(element).let { ConcertCard(it.id, it.city, it.seatsLeft) }
            else -> json.decodeFromJsonElement<AnyDto>(element).let { UnknownCard(it.id, it.fallbackText) }
        }
    } catch (e: IllegalArgumentException) { // SerializationException is one of them
        null // 👈 one broken card, and not a broken evening
    }

    private fun mood(word: String) = Mood.entries.firstOrNull { it.name.equals(word, ignoreCase = true) } ?: Mood.UNKNOWN
}
