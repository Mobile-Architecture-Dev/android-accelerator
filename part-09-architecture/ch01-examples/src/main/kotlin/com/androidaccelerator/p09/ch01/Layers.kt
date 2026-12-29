package com.androidaccelerator.p09.ch01

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

data class Recipe(val id: Int, val title: String, val minutes: Int, val favorite: Boolean = false)

/** Data layer. The network only delivers. What's true is in [store], and nowhere else. */
class RecipeRepository(private val server: RecipeServer) {
    private val store = MutableStateFlow<List<Recipe>>(emptyList()) // 👈 in a real app: the database

    val recipes: Flow<List<Recipe>> = store

    suspend fun refresh() {
        val fresh = server.recipes()
        store.update { old -> fresh.map { new -> new.copy(favorite = old.any { it.id == new.id && it.favorite }) } }
    }

    fun toggleFavorite(id: Int) = store.update { all -> all.map { if (it.id == id) it.copy(favorite = !it.favorite) else it } }
}

fun interface RecipeServer { suspend fun recipes(): List<Recipe> }

/** UI layer. State flows down, and events come up as function calls. */
data class RecipesUiState(val rows: List<String>, val badge: String)

class RecipesStateHolder(private val repository: RecipeRepository) {
    val state: Flow<RecipesUiState> = repository.recipes.map { all ->
        RecipesUiState(rows = all.map { "${if (it.favorite) "♥" else "♡"} ${it.title}" }, badge = "${all.count { it.favorite }}")
    }

    fun onHeartClick(id: Int) = repository.toggleFavorite(id)
}
