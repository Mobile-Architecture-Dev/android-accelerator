package com.androidaccelerator.p13.ch01.stunt

import java.io.File
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

data class Plant(val id: Long, val name: String, val wateredOnDay: Int)

class NameTaken(name: String) : IllegalArgumentException("There's already a plant called $name")

/** What everybody may rely on. GardenContract checks it. */
interface Garden {
    /** Always sorted by name. Upper and lower case don't matter. The first list comes at once. */
    val plants: Flow<List<Plant>>

    /** A new plant with an id that nobody ever had. Throws [NameTaken]. */
    suspend fun add(name: String): Plant

    /** An unknown id does nothing. */
    suspend fun water(id: Long, day: Int)

    suspend fun remove(id: Long)
}

/** The real one. It writes a file, and that's why nobody wants it in a ViewModel test. */
class FileGarden(private val file: File) : Garden {
    override val plants = MutableStateFlow<List<Plant>>(emptyList())
    private var nextId = 1L

    override suspend fun add(name: String): Plant {
        if (plants.value.any { it.name.equals(name, ignoreCase = true) }) throw NameTaken(name)
        val plant = Plant(nextId++, name, wateredOnDay = 0)
        save(plants.value + plant)
        return plant
    }

    override suspend fun water(id: Long, day: Int) =
        save(plants.value.map { if (it.id == id) it.copy(wateredOnDay = day) else it })

    override suspend fun remove(id: Long) = save(plants.value.filter { it.id != id })

    @Throws(IOException::class)
    private fun save(all: List<Plant>) {
        val sorted = all.sortedBy { it.name.lowercase() }
        file.writeText(sorted.joinToString("\n") { "${it.id};${it.name};${it.wateredOnDay}" })
        plants.value = sorted
    }
}
