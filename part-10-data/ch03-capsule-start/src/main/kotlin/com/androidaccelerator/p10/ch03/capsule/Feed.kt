package com.androidaccelerator.p10.ch03.capsule

/** What the app wants to have. No annotations: these classes don't know JSON. */
data class Feed(val cards: List<Card>, val dropped: Int)

sealed interface Card { val id: String }
data class SongCard(override val id: String, val title: String, val mood: Mood) : Card
data class ConcertCard(override val id: String, val city: String, val seatsLeft: Int?) : Card
/** From an app version that doesn't exist yet. */
data class UnknownCard(override val id: String, val fallbackText: String) : Card

enum class Mood { CALM, LOUD, UNKNOWN }
