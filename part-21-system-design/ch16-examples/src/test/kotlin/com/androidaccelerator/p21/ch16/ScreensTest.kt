package com.androidaccelerator.p21.ch16

import kotlin.test.Test
import kotlin.test.assertEquals

class ScreensTest {
    private val cleaner = Cleaner(Catalog(mapOf("text" to 1, "column" to 1, "card" to 2), mapOf("text" to setOf("value"))))
    private fun text(value: String) = Block("text", props = mapOf("value" to value))

    @Test fun `what's unknown is replaced, and the rest stays`() {
        val page = listOf(text("Hi"), Block("carousel3d", fallback = text("Three offers")), Block("hologram"), text("Bye"))
        val result = cleaner.clean(page)
        assertEquals(listOf("Hi", "Three offers", "Bye"), result.blocks.map { it.props["value"] })
        assertEquals(listOf("carousel3d:1", "hologram:1"), result.skipped)
    }

    @Test fun `a known block in a version that's too new is unknown, too`() {
        val result = cleaner.clean(listOf(Block("card", 3, fallback = Block("card", 2))))
        assertEquals(2, result.blocks.single().version)
    }

    @Test fun `without a required value, the block is skipped, also deep inside`() {
        val result = cleaner.clean(listOf(Block("column", children = listOf(Block("text"), text("ok")))))
        assertEquals(1, result.blocks.single().children.size)
    }

    @Test fun `an endless tree ends`() {
        var tree = text("deep")
        repeat(5_000) { tree = Block("column", children = listOf(tree)) }
        assertEquals(listOf("column: too much"), cleaner.clean(listOf(tree)).skipped)
    }

    @Test fun `the app says what it can do`() =
        assertEquals("card:2,column:1,text:1", Catalog(mapOf("text" to 1, "column" to 1, "card" to 2)).header())
}
