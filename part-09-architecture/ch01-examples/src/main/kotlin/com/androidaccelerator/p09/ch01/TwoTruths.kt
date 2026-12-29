package com.androidaccelerator.p09.ch01

/** ❌ Two places know what a favorite is. They agree, until the first day on which they don't. */
class ListScreen(recipes: List<Recipe>) {
    private val favorites = recipes.filter { it.favorite }.map { it.id }.toMutableSet() // 👈 a copy
    fun toggle(id: Int) { if (!favorites.add(id)) favorites.remove(id) }
    fun heart(id: Int) = if (id in favorites) "♥" else "♡"
}

class DetailScreen(private var recipe: Recipe) {
    fun toggle() { recipe = recipe.copy(favorite = !recipe.favorite) } // 👈 and another one
    fun heart() = if (recipe.favorite) "♥" else "♡"
}
