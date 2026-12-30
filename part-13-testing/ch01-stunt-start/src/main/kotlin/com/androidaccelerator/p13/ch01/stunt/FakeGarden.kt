package com.androidaccelerator.p13.ch01.stunt

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

/** Works like the real one, but without a file. In a real project, it lives in the test code. */
class FakeGarden(vararg names: String) : Garden {
    /** For tests: from now on, every change fails, as if the disk were full. */
    var diskFull = false

    // TODO: what's the smallest thing that keeps every promise of Garden?
    override val plants: Flow<List<Plant>> = emptyFlow()

    override suspend fun add(name: String): Plant = Plant(0, name, wateredOnDay = 0)

    override suspend fun water(id: Long, day: Int) = Unit

    override suspend fun remove(id: Long) = Unit
}
