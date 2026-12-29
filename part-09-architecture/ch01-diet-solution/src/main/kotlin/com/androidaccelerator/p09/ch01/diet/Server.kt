package com.androidaccelerator.p09.ch01.diet

/** This is what the server sends. We can't change it. `fav` is 0 or 1, and the names have spaces around them. */
data class StationJson(val id: Int, val nm: String, val fav: Int)

interface StationServer {
    suspend fun stations(): List<StationJson>
    suspend fun setFavorite(id: Int, favorite: Boolean)
}
