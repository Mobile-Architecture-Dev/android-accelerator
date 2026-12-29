package com.androidaccelerator.p09.ch01.diet.domain

import com.androidaccelerator.p09.ch01.diet.StationJson

interface IStationRepository { suspend fun getStations(): List<StationJson> }

interface IFavoritesRepository { suspend fun setFavorite(id: Int, favorite: Boolean) }

interface IGetStationsUseCase { suspend operator fun invoke(): List<StationJson> }

class GetStationsUseCaseImpl(private val repository: IStationRepository) : IGetStationsUseCase {
    override suspend operator fun invoke(): List<StationJson> = repository.getStations()
}

interface ISetFavoriteUseCase { suspend operator fun invoke(id: Int, favorite: Boolean) }

class SetFavoriteUseCaseImpl(private val repository: IFavoritesRepository) : ISetFavoriteUseCase {
    override suspend operator fun invoke(id: Int, favorite: Boolean) = repository.setFavorite(id, favorite)
}
