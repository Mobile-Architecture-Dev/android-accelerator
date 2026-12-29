package com.androidaccelerator.p09.ch01

/** Open/closed: a new kind of sharing is a new class, and [ShareSheet] stays as it is. */
interface ShareTarget { val label: String; fun share(recipe: Recipe): String }

class CopyLink : ShareTarget { override val label = "Copy link"; override fun share(recipe: Recipe) = "https://recipes.example/${recipe.id}" }
class PlainText : ShareTarget { override val label = "Text"; override fun share(recipe: Recipe) = "${recipe.title}, ${recipe.minutes} min" }

class ShareSheet(private val targets: List<ShareTarget>) {
    fun labels() = targets.map { it.label }
    fun share(label: String, recipe: Recipe) = targets.first { it.label == label }.share(recipe)
}

/** Interface segregation: a screen that only reads shouldn't be able to delete. */
interface RecipeReader { fun find(id: Int): Recipe? }
interface RecipeWriter { fun delete(id: Int) }

/** ❌ Liskov: it says "I'm a writer", and then it isn't one. */
class ReadOnlyBook : RecipeReader, RecipeWriter {
    override fun find(id: Int): Recipe? = null
    override fun delete(id: Int): Unit = throw UnsupportedOperationException()
}
