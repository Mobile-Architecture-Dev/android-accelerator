package com.example.city.maps

import com.example.city.net.Net

class Maps(private val net: Net) {
    fun show(): String = "maps: " + net.get("/tiles")
}
