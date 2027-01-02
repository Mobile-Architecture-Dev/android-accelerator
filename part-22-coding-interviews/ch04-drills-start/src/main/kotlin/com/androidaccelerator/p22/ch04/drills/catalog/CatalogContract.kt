package com.androidaccelerator.p22.ch04.drills.catalog

import java.io.IOException
import kotlinx.coroutines.delay

data class Product(val id: String, val name: String, val cents: Long, val inStock: Boolean)
data class Page(val products: List<Product>, val hasMore: Boolean)

interface CatalogApi {
    /** Pages start at 0. Throws an IOException without a network. */
    suspend fun search(query: String, onlyInStock: Boolean, page: Int): Page
}

data class CatalogState(val query: String = "", val onlyInStock: Boolean = false, val results: Results = Results.Loading)

sealed interface Results {
    data object Loading : Results
    data object Empty : Results
    data object Failed : Results
    data class Content(val products: List<Product>, val hasMore: Boolean, val tail: Tail = Tail.IDLE) : Results
}

enum class Tail { IDLE, LOADING, FAILED }

/** Slow on purpose, and each fifth request fails. */
class FakeCatalogApi : CatalogApi {
    private val kinds = listOf("Lamp", "Teapot", "Chair", "Scarf", "Notebook", "Mug")
    private val all = List(120) { Product("p$it", "${kinds[it % kinds.size]} ${it + 1}", 500L + it * 75, it % 4 != 0) }
    private var requests = 0

    override suspend fun search(query: String, onlyInStock: Boolean, page: Int): Page {
        delay(800)
        if (++requests % 5 == 0) throw IOException("No network")
        val hits = all.filter { it.name.contains(query.trim(), ignoreCase = true) && (!onlyInStock || it.inStock) }
        return Page(hits.drop(page * 20).take(20), hasMore = hits.size > (page + 1) * 20)
    }
}
