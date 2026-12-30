package com.androidaccelerator.p13.ch02.inspector

open class SearchViewModelTest : InspectedTest() {
    /** Always create the ViewModel with this function. The inspector puts broken ones in here. */
    open fun create(books: Books): SearchModel = SearchViewModel(books)

    // TODO: your tests. Dispatchers.Main is already replaced, so runTest and Turbine work.
}
