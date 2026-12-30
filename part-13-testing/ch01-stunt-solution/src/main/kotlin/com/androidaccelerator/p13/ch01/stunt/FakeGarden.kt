package com.androidaccelerator.p13.ch01.stunt

import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/** Works like the real one, but without a file. In a real project, it lives in the test code. */
class FakeGarden(vararg names: String) : Garden {
    override val plants = MutableStateFlow<List<Plant>>(emptyList())
    private var nextId = 1L

    /** For tests: from now on, every change fails, as if the disk were full. */
    var diskFull = false

    init { names.forEach(::plant) }

    override suspend fun add(name: String): Plant {
        checkDisk()
        return plant(name)
    }

    override suspend fun water(id: Long, day: Int) {
        checkDisk()
        plants.update { all -> all.map { if (it.id == id) it.copy(wateredOnDay = day) else it } }
    }

    override suspend fun remove(id: Long) {
        checkDisk()
        plants.update { all -> all.filter { it.id != id } }
    }

    private fun plant(name: String): Plant {
        if (plants.value.any { it.name.equals(name, ignoreCase = true) }) throw NameTaken(name)
        val plant = Plant(nextId++, name, wateredOnDay = 0)
        plants.update { all -> (all + plant).sortedBy { it.name.lowercase() } }
        return plant
    }

    private fun checkDisk() { if (diskFull) throw IOException("No space left") }
}
