package com.androidaccelerator.p22.ch04.drills.catalog

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Drill 1, 60 minutes. A list of products, 20 per page.
 * - Search while typing, and a switch "only in stock". Both stay after rotation and process death.
 * - At the end of the list, the next page is loaded. If that fails, the list stays, with a "Retry" at the end.
 * - Loading, nothing found, no network.
 * - After 40 minutes: "The backend sometimes sends a product twice." Each one may only appear once.
 */
class CatalogViewModel(private val api: CatalogApi, private val saved: SavedStateHandle) : ViewModel() {
    val state: StateFlow<CatalogState> = MutableStateFlow(CatalogState())

    fun onQuery(query: String) { /* TODO */ }
    fun onOnlyInStock(on: Boolean) { /* TODO */ }
    fun onEndReached() { /* TODO */ }
    fun onRetry() { /* TODO: everything, or only the last page? */ }
}
