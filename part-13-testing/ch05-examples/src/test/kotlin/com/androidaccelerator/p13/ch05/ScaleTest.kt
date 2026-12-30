package com.androidaccelerator.p13.ch05

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.json.Json

class ScaleTest {
    private val app = mapOf(
        "app" to setOf("feature-cart", "feature-search", "feature-profile"),
        "feature-cart" to setOf("data-cart", "ui"),
        "feature-search" to setOf("data-books", "ui"),
        "feature-profile" to setOf("data-user", "ui"),
        "data-cart" to setOf("network"),
        "data-books" to setOf("network"),
        "data-user" to setOf("network"),
        "ui" to emptySet(),
        "network" to emptySet(),
    )

    @Test fun `a change at the edge is cheap, a change in the middle isn't`() {
        assertEquals(setOf("feature-cart", "app"), affected(setOf("feature-cart"), app))
        assertEquals(setOf("data-cart", "feature-cart", "app"), affected(setOf("data-cart"), app))
        assertEquals(8, affected(setOf("network"), app).size) // 👈 everything but ui
    }

    /** Lives in the app's repository, and is sent to the server's build. */
    private val example = Json.parseToJsonElement("""{ "id": 1, "title": "Emma", "authors": [ { "name": "Jane" } ] }""")

    @Test fun `more is fine`() {
        val answer = """{ "id": 7, "title": "Dune", "pages": 600, "authors": [ { "name": "Frank", "born": 1920 } ] }"""
        assertEquals(emptyList(), broken(example, Json.parseToJsonElement(answer)))
    }

    @Test fun `missing or different isn't`() {
        val answer = """{ "id": "7", "authors": [ { "name": "Frank" }, { "fullName": "Brian" } ] }"""
        assertEquals(
            listOf("$.id was a number, and is now a text", "$.title is missing", "$.authors[1].name is missing"),
            broken(example, Json.parseToJsonElement(answer)),
        )
    }
}
