package com.androidaccelerator.p13.ch01.stunt

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest

/** The promises. Every Garden has to keep them, the real one and the fake. */
abstract class GardenContract {
    abstract val garden: Garden

    private suspend fun names() = garden.plants.first().map { it.name }

    @Test fun `1 - an empty garden is an empty list, at once`() = runTest {
        assertEquals(emptyList(), garden.plants.first())
    }

    @Test fun `2 - what was planted is there`() = runTest {
        val fern = garden.add("Fern")
        assertEquals(listOf(fern), garden.plants.first())
    }

    @Test fun `3 - sorted by name, whatever the case`() = runTest {
        listOf("moss", "Rose", "Aloe").forEach { garden.add(it) }
        assertEquals(listOf("Aloe", "moss", "Rose"), names())
    }

    @Test fun `4 - no name twice`() = runTest {
        garden.add("Fern")
        assertFailsWith<NameTaken> { garden.add("FERN") }
        assertEquals(listOf("Fern"), names())
    }

    @Test fun `5 - water goes to one plant only`() = runTest {
        val fern = garden.add("Fern")
        garden.add("Moss")
        garden.water(fern.id, day = 3)
        garden.water(id = 999, day = 4)
        assertEquals(listOf(3, 0), garden.plants.first().map { it.wateredOnDay })
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test fun `6 - whoever listens hears every change, and only changes`() = runTest {
        val sizes = mutableListOf<Int>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { garden.plants.collect { sizes += it.size } }
        val fern = garden.add("Fern")
        garden.water(fern.id, day = 0) // nothing changes
        garden.remove(fern.id)
        assertEquals(listOf(0, 1, 0), sizes)
    }

    @Test fun `7 - an id is never used again`() = runTest {
        val first = garden.add("Fern")
        garden.remove(first.id)
        assertNotEquals(first.id, garden.add("Fern").id)
    }
}
