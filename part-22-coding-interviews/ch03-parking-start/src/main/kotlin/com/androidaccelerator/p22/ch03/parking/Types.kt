package com.androidaccelerator.p22.ch03.parking

enum class Vehicle { MOTORCYCLE, CAR, VAN }
enum class SpotSize { SMALL, MEDIUM, LARGE }
data class Spot(val id: String, val size: SpotSize, val charger: Boolean = false)
data class Ticket(val number: Int, val spot: Spot, val vehicle: Vehicle, val enteredAt: Long, val wantsCharger: Boolean = false)

const val HOUR = 60L // all times are in minutes, and all money is in cents
