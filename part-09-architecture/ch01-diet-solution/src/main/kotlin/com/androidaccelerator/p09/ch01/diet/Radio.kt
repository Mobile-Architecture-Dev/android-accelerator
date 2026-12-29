package com.androidaccelerator.p09.ch01.diet

import com.androidaccelerator.p09.ch01.diet.data.StationRepository
import com.androidaccelerator.p09.ch01.diet.ui.Badge
import com.androidaccelerator.p09.ch01.diet.ui.Player
import com.androidaccelerator.p09.ch01.diet.ui.StationList

/** Puts everything together. The tests only use this class, and the names in it have to stay. */
class Radio(server: StationServer) {
    private val repository = StationRepository(server)
    val list = StationList(repository)
    val badge = Badge(repository)
    val player = Player(repository)
    suspend fun load() = repository.load()
}
