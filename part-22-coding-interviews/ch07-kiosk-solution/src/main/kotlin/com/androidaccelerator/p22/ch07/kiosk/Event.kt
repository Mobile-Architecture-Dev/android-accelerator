package com.androidaccelerator.p22.ch07.kiosk

/** A kiosk lends power banks. Times are in minutes, money is in cents. */
sealed interface Event {
    val at: Int
    data class Taken(val bank: String, val user: String, override val at: Int) : Event
    data class Returned(val bank: String, override val at: Int) : Event
}
