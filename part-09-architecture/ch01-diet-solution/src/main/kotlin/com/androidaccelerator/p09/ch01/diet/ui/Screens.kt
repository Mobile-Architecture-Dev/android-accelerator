package com.androidaccelerator.p09.ch01.diet.ui

import com.androidaccelerator.p09.ch01.diet.data.StationRepository
import kotlinx.coroutines.flow.map

class StationList(repository: StationRepository) {
    val rows = repository.stations.map { all -> all.map { "${if (it.favorite) "♥" else "♡"} ${it.name}" } }
}

class Badge(repository: StationRepository) {
    val text = repository.stations.map { all -> all.count { it.favorite }.toString() }
}

class Player(private val repository: StationRepository) {
    suspend fun toggleFavorite(id: Int) = repository.toggleFavorite(id)
}
