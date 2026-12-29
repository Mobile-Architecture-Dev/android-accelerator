package com.androidaccelerator.p09.ch01

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/** ❌ It has a name, a file, a test and a place in the DI graph. It just doesn't do anything. */
class GetRecipesUseCase(private val repository: RecipeRepository) {
    operator fun invoke(): Flow<List<Recipe>> = repository.recipes
}

/** ✅ A rule of the business, built from two sources, and needed on three screens. */
class DinnerForTonightUseCase(private val recipes: Flow<List<Recipe>>, private val allergies: Flow<Set<Int>>) {
    operator fun invoke(minutesLeft: Int): Flow<Recipe?> = combine(recipes, allergies) { all, forbidden ->
        all.filter { it.id !in forbidden && it.minutes <= minutesLeft }
            .sortedWith(compareByDescending<Recipe> { it.favorite }.thenBy { it.minutes })
            .firstOrNull()
    }
}
