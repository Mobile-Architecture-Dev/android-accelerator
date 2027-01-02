package com.androidaccelerator.p21.ch10

enum class State { FOUND, UPLOADING, SAFE }

data class Photo(val id: Long, val state: State, val onPhone: Boolean = true)

/** Only what the server has confirmed may be deleted. Everything else is a nightmare. */
fun mayFreeSpace(photos: List<Photo>): List<Long> = photos.filter { it.state == State.SAFE && it.onPhone }.map { it.id }

data class Phone(val charging: Boolean, val unmetered: Boolean, val batteryLow: Boolean, val userIsWaiting: Boolean)

/** Photos first, as they're small and dear. Videos wait for the Wi-Fi and the charger. */
fun mayUpload(isVideo: Boolean, phone: Phone): Boolean = when {
    phone.userIsWaiting -> true
    phone.batteryLow || !phone.unmetered -> false
    else -> !isVideo || phone.charging
}
