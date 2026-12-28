@file:OptIn(ExperimentalCoroutinesApi::class)

package com.androidaccelerator.p02.ch04.typeahead

import com.androidaccelerator.p02.ch04.typeahead.SearchState.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class SearchTest {
    /** Types each text, and waits the given time after it. */
    private fun typing(vararg steps: Pair<String, Long>) = flow {
        for ((text, pause) in steps) { emit(text); delay(pause) }
    }

    @Test fun `1 - one request after a pause of 300 ms`() = runTest {
        val asked = mutableListOf<Pair<String, Long>>()
        val api = SearchApi { asked += it to currentTime; listOf("$it!") }
        val states = searchStates(typing("ko" to 100, "kot" to 100, "kotlin" to 1_000), api).toList()
        assertEquals(listOf("kotlin" to 500L), asked)
        assertEquals(listOf(Loading("kotlin"), Results("kotlin", listOf("kotlin!"))), states)
    }

    @Test fun `2 - the same text again does not search again`() = runTest {
        var requests = 0
        val api = SearchApi { requests++; emptyList() }
        searchStates(typing("kotlin" to 1_000, "kotlin " to 1_000, "kotli" to 100, "kotlin" to 1_000), api).toList()
        assertEquals(1, requests)
    }

    @Test fun `3 - a new text cancels the old request`() = runTest {
        val finished = mutableListOf<String>()
        val api = SearchApi { q -> delay(if (q == "ja") 5_000 else 100); finished += q; listOf(q) }
        val states = searchStates(typing("ja" to 1_000, "java" to 9_000), api).toList()
        assertEquals(listOf("java"), finished)
        assertEquals(listOf(Loading("ja"), Loading("java"), Results("java", listOf("java"))), states)
    }

    @Test fun `4 - less than two letters is Idle, without a request and without waiting`() = runTest {
        val api = SearchApi { error("no request, please") }
        val states = searchStates(typing("k" to 0), api).toList()
        assertEquals(listOf<SearchState>(Idle), states)
        assertEquals(0, currentTime)
    }

    @Test fun `5 - after an error, the search still works`() = runTest {
        var online = false
        val api = SearchApi { if (online) listOf("found") else throw IOException("offline") }
        val typed = flow { emit("kotlin"); delay(1_000); online = true; emit("java"); delay(1_000) }
        assertEquals(
            listOf(Loading("kotlin"), Failed("kotlin"), Loading("java"), Results("java", listOf("found"))),
            searchStates(typed, api).toList(),
        )
        assertFailsWith<IllegalStateException> { searchStates(typing("bug" to 1_000), { error("a bug") }).toList() }
    }
}
