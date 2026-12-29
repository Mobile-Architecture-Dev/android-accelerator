package com.androidaccelerator.p09.ch06.metro

import dev.zacsweers.metro.createGraphFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

class MetroTest {
    @Test fun `a graph without a single generated source file`() {
        val graph = createGraphFactory<AppGraph.Factory>().create("Green")
        assertEquals(listOf("Green Fern"), graph.repository.names()); assertSame(graph.database, graph.database)
    }
}
