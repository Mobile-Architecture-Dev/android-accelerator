package com.androidaccelerator.p09.ch01.diet

import com.androidaccelerator.p09.ch01.diet.data.FavoritesRepositoryImpl
import com.androidaccelerator.p09.ch01.diet.data.StationRemoteDataSourceImpl
import com.androidaccelerator.p09.ch01.diet.data.StationRepositoryImpl
import com.androidaccelerator.p09.ch01.diet.domain.GetStationsUseCaseImpl
import com.androidaccelerator.p09.ch01.diet.domain.SetFavoriteUseCaseImpl
import com.androidaccelerator.p09.ch01.diet.ui.Badge
import com.androidaccelerator.p09.ch01.diet.ui.Player
import com.androidaccelerator.p09.ch01.diet.ui.StationList

/** Puts everything together. The tests only use this class, and the names in it have to stay. */
class Radio(server: StationServer) {
    private val getStations = GetStationsUseCaseImpl(StationRepositoryImpl(StationRemoteDataSourceImpl(server)))
    private val setFavorite = SetFavoriteUseCaseImpl(FavoritesRepositoryImpl(server))
    val list = StationList(getStations)
    val badge = Badge(getStations)
    val player = Player(getStations, setFavorite)
    suspend fun load() { list.load(); badge.load(); player.load() }
}
