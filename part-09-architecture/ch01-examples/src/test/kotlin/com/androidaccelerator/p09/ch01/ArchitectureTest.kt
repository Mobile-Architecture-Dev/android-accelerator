package com.androidaccelerator.p09.ch01

import com.androidaccelerator.p09.ch01.direction.data.CsvPriceList
import com.androidaccelerator.p09.ch01.direction.domain.Checkout
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest

class ArchitectureTest {
    private val soup = Recipe(1, "Soup", 20)
    private val stew = Recipe(2, "Stew", 90)

    @Test fun `one source of truth, so the row and the badge always agree`() = runTest {
        val repository = RecipeRepository { listOf(soup, stew) }.also { it.refresh() }
        val screen = RecipesStateHolder(repository)
        screen.onHeartClick(1)
        assertEquals(RecipesUiState(listOf("♥ Soup", "♡ Stew"), "1"), screen.state.first())
        repository.refresh() // the server knows nothing about hearts
        assertEquals("1", screen.state.first().badge)
    }

    @Test fun `two sources of truth drift apart`() {
        val list = ListScreen(listOf(soup)); val detail = DetailScreen(soup)
        detail.toggle()
        assertEquals("♥", detail.heart())
        assertEquals("♡", list.heart(1)) // the same recipe, the same moment
    }

    @Test fun `the rule can be tested without a file, a database, or a phone`() {
        assertEquals(4_500, Checkout(prices = { 2_500 }).total(listOf("pan", "pot")))
        assertEquals(2_500, Checkout(CsvPriceList("pan;2500")).total(listOf("pan")))
    }

    @Test fun `dinner is quick, allowed, and a favorite if possible`() = runTest {
        val all = listOf(soup, stew, Recipe(3, "Nut salad", 5), Recipe(4, "Omelet", 15), Recipe(5, "Pasta", 25, favorite = true))
        assertEquals("Pasta", DinnerForTonightUseCase(flowOf(all), flowOf(setOf(3)))(30).first()?.title)
        assertEquals("Omelet", DinnerForTonightUseCase(flowOf(all), flowOf(setOf(3)))(15).first()?.title)
    }

    @Test fun `domain knows nobody`() {
        val imports = File("src/main/kotlin").walk().filter { it.isFile && "/domain/" in it.path }
            .flatMap { f -> f.readLines().filter { it.startsWith("import ") }.map { f.name to it } }.toList()
        assertTrue(imports.none { (_, line) -> ".data." in line || "import android" in line }, "$imports")
    }
}
