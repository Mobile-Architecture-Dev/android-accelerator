package com.androidaccelerator.p09.ch01.diet.data

import com.androidaccelerator.p09.ch01.diet.StationJson
import com.androidaccelerator.p09.ch01.diet.StationServer
import com.androidaccelerator.p09.ch01.diet.domain.Station
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** The only place that knows which stations are favorites. */
class StationRepository(private val server: StationServer) {
    private val _stations = MutableStateFlow<List<Station>>(emptyList())
    val stations: StateFlow<List<Station>> = _stations.asStateFlow()

    suspend fun load() { _stations.value = server.stations().map { it.toStation() } }

    suspend fun toggleFavorite(id: Int) {
        val favorite = !(_stations.value.firstOrNull { it.id == id } ?: return).favorite
        setLocally(id, favorite) // 👈 at once, so that the heart reacts immediately
        try { server.setFavorite(id, favorite) } catch (e: IOException) { setLocally(id, !favorite) }
    }

    private fun setLocally(id: Int, favorite: Boolean) =
        _stations.update { all -> all.map { if (it.id == id) it.copy(favorite = favorite) else it } }
}

private fun StationJson.toStation() = Station(id, nm.trim(), fav == 1)
