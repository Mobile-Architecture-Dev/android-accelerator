package com.androidaccelerator.p09.ch01.diet.data

import com.androidaccelerator.p09.ch01.diet.StationJson
import com.androidaccelerator.p09.ch01.diet.StationServer
import com.androidaccelerator.p09.ch01.diet.domain.IFavoritesRepository
import com.androidaccelerator.p09.ch01.diet.domain.IStationRepository

interface IStationDataSource { suspend fun getStations(): List<StationJson> }

class StationRemoteDataSourceImpl(private val server: StationServer) : IStationDataSource {
    override suspend fun getStations(): List<StationJson> = server.stations()
}

class StationRepositoryImpl(private val source: IStationDataSource) : IStationRepository {
    override suspend fun getStations(): List<StationJson> = source.getStations()
}

class FavoritesRepositoryImpl(private val server: StationServer) : IFavoritesRepository {
    override suspend fun setFavorite(id: Int, favorite: Boolean) { runCatching { server.setFavorite(id, favorite) } }
}
