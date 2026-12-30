package com.androidaccelerator.p10.ch03.capsule

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Works with today's server. Only with today's. */
class FeedParser {
    @Serializable private class FeedDto(val cards: List<CardDto>)

    @Serializable private sealed interface CardDto {
        @Serializable @SerialName("song") class Song(val id: String, val title: String, val mood: MoodDto) : CardDto
        @Serializable @SerialName("concert") class Concert(val id: String, val city: String, @SerialName("seats_left") val seatsLeft: Int) : CardDto
    }
    @Serializable private enum class MoodDto { @SerialName("calm") CALM, @SerialName("loud") LOUD }

    // TODO: new fields, new types, new moods, missing values, and one broken card among ten good ones
    fun parse(text: String): Feed = Feed(
        Json.decodeFromString<FeedDto>(text).cards.map { card ->
            when (card) {
                is CardDto.Song -> SongCard(card.id, card.title, Mood.valueOf(card.mood.name))
                is CardDto.Concert -> ConcertCard(card.id, card.city, card.seatsLeft)
            }
        },
        dropped = 0,
    )
}
