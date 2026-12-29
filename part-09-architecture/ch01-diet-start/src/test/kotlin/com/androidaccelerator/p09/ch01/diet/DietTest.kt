package com.androidaccelerator.p09.ch01.diet

import java.io.File
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class DietTest {
    private class FakeServer : StationServer {
        var online = true
        val sent = mutableListOf<Pair<Int, Boolean>>()
        override suspend fun stations() = listOf(StationJson(1, " Jazz FM ", 1), StationJson(2, "News 24", 0))
        override suspend fun setFavorite(id: Int, favorite: Boolean) {
            if (!online) throw IOException("no network")
            sent += id to favorite
        }
    }
    private val server = FakeServer()
    private val radio = Radio(server)
    private val sources = File("src/main/kotlin").walk().filter { it.extension == "kt" && it.name != "Server.kt" }.toList()
    private fun code(file: File) = file.readText().replace(Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL), "")

    @Test fun `1 the list shows clean names`() = runTest {
        radio.load()
        assertEquals(listOf("♥ Jazz FM", "♡ News 24"), radio.list.rows.first())
    }

    @Test fun `2 a heart in the player is a heart in the list`() = runTest {
        radio.load()
        radio.player.toggleFavorite(2)
        assertEquals(listOf("♥ Jazz FM", "♥ News 24"), radio.list.rows.first())
    }

    @Test fun `3 and the counter knows it too`() = runTest {
        radio.load()
        assertEquals("1", radio.badge.text.first())
        radio.player.toggleFavorite(2)
        assertEquals("2", radio.badge.text.first())
        assertEquals(listOf(2 to true), server.sent)
    }

    @Test fun `4 without a network, the heart goes back`() = runTest {
        radio.load()
        server.online = false
        radio.player.toggleFavorite(2)
        assertEquals(listOf("♥ Jazz FM", "♡ News 24"), radio.list.rows.first())
        assertEquals("1", radio.badge.text.first())
    }

    @Test fun `5 the names from the server stay in the data layer`() {
        val leaks = sources.filter { "StationJson" in code(it) && "/data/" !in it.path }.map { it.name }
        assertEquals(emptyList(), leaks)
    }

    @Test fun `6 nobody only passes things through`() {
        val empty = sources.filter { Regex("operator fun invoke\\([^)]*\\)[^=\\n{]*= \\w+\\.\\w+(\\([^)]*\\))?\\s*$", RegexOption.MULTILINE).containsMatchIn(code(it)) }.map { it.name }
        assertEquals(emptyList(), empty)
    }

    @Test fun `7 the diet worked`() {
        val types = sources.sumOf { Regex("^\\s*(?:\\w+ )*(class|interface|object) \\w+", RegexOption.MULTILINE).findAll(code(it)).count() }
        assertTrue(types <= 7, "$types types for one heart")
    }
}
