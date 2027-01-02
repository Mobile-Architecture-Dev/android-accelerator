package com.androidaccelerator.p22.ch04.drills.catalog

import androidx.lifecycle.SavedStateHandle
import com.androidaccelerator.p22.ch04.drills.MainDispatcherRule
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class CatalogTest {
    @get:Rule val main = MainDispatcherRule()

    private fun product(id: Int) = Product("p$id", "Product $id", 100, true)
    private val requests = mutableListOf<String>()
    private var answer: suspend (String, Int) -> Page = { _, page -> Page(List(2) { product(page * 2 + it) }, hasMore = page < 2) }
    private val api = object : CatalogApi {
        override suspend fun search(query: String, onlyInStock: Boolean, page: Int): Page {
            requests += "$query/$onlyInStock/$page"
            return answer(query, page)
        }
    }
    private val saved = SavedStateHandle()
    private fun check(block: suspend TestScope.(CatalogViewModel) -> Unit) = runTest { CatalogViewModel(api, saved).let { advanceUntilIdle(); block(it) } }
    private val CatalogViewModel.ids get() = (state.value.results as? Results.Content)?.products?.map { it.id }

    @Test fun `the first page, and then the next`() = check { model ->
        assertEquals(listOf("p0", "p1"), model.ids)
        model.onEndReached(); model.onEndReached(); advanceUntilIdle()
        assertEquals(listOf("p0", "p1", "p2", "p3"), model.ids)
        assertEquals(listOf("/false/0", "/false/1"), requests)
    }

    @Test fun `typing three letters is one request`() = check { model ->
        for (text in listOf("t", "te", "tea")) { model.onQuery(text); advanceTimeBy(100) }
        advanceUntilIdle()
        assertEquals(listOf("/false/0", "tea/false/0"), requests)
    }

    @Test fun `a slow old answer never replaces a new one`() = check { model ->
        answer = { query, _ -> delay(if (query == "a") 5000 else 10); Page(listOf(Product(query, query, 1, true)), false) }
        model.onQuery("a"); advanceTimeBy(1000); model.onQuery("b"); advanceUntilIdle()
        assertEquals(listOf("b"), model.ids)
    }

    @Test fun `no next page while a new search is waiting`() = check { model ->
        model.onQuery("tea"); model.onEndReached(); advanceUntilIdle()
        assertEquals(listOf("/false/0", "tea/false/0"), requests)
        assertEquals(listOf("p0", "p1"), model.ids)
    }

    @Test fun `if the next page fails, the list stays`() = check { model ->
        val good = answer
        answer = { _, _ -> throw IOException() }
        model.onEndReached(); advanceUntilIdle()
        assertEquals(Results.Content(listOf(product(0), product(1)), true, Tail.FAILED), model.state.value.results)
        answer = good
        model.onRetry(); advanceUntilIdle()
        assertEquals(listOf("p0", "p1", "p2", "p3"), model.ids)
    }

    @Test fun `nothing found, no network, and trying again`() = check { model ->
        answer = { _, _ -> Page(emptyList(), false) }
        model.onQuery("x"); advanceUntilIdle()
        assertEquals(Results.Empty, model.state.value.results)
        answer = { _, _ -> throw IOException() }
        model.onOnlyInStock(true); advanceUntilIdle()
        assertEquals(Results.Failed, model.state.value.results)
        answer = { _, _ -> Page(listOf(product(1)), false) }
        model.onRetry(); advanceUntilIdle()
        assertEquals(listOf("p1"), model.ids)
    }

    @Test fun `a product that comes twice appears once`() = check { model ->
        answer = { _, _ -> Page(listOf(product(1), product(2)), false) }
        model.onEndReached(); advanceUntilIdle()
        assertEquals(listOf("p0", "p1", "p2"), model.ids)
    }

    @Test fun `search and switch survive the process`() = check { model ->
        model.onQuery("tea"); model.onOnlyInStock(true); advanceUntilIdle()
        val next = CatalogViewModel(api, saved); advanceUntilIdle()
        assertEquals("tea" to true, next.state.value.run { query to onlyInStock })
        assertEquals("tea/true/0", requests.last())
    }
}
