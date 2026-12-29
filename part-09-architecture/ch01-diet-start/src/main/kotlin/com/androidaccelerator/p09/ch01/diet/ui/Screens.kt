package com.androidaccelerator.p09.ch01.diet.ui

import com.androidaccelerator.p09.ch01.diet.StationJson
import com.androidaccelerator.p09.ch01.diet.domain.IGetStationsUseCase
import com.androidaccelerator.p09.ch01.diet.domain.ISetFavoriteUseCase
import kotlinx.coroutines.flow.MutableStateFlow

abstract class BaseScreen(protected val getStations: IGetStationsUseCase) {
    protected var stations: List<StationJson> = emptyList()
    open suspend fun load() { stations = getStations() }
}

class StationList(getStations: IGetStationsUseCase) : BaseScreen(getStations) {
    val rows = MutableStateFlow<List<String>>(emptyList())
    override suspend fun load() {
        super.load()
        rows.value = stations.map { "${if (it.fav == 1) "♥" else "♡"} ${it.nm}" }
    }
}

class Badge(getStations: IGetStationsUseCase) : BaseScreen(getStations) {
    val text = MutableStateFlow("")
    override suspend fun load() {
        super.load()
        text.value = stations.count { it.fav == 1 }.toString()
    }
}

class Player(getStations: IGetStationsUseCase, private val setFavorite: ISetFavoriteUseCase) : BaseScreen(getStations) {
    suspend fun toggleFavorite(id: Int) {
        stations = stations.map { if (it.id == id) it.copy(fav = 1 - it.fav) else it }
        setFavorite(id, stations.first { it.id == id }.fav == 1)
    }
}
