package com.androidaccelerator.p09.ch06.metro

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

@SingleIn(AppScope::class) @Inject class Database

interface PlantRepository { fun names(): List<String> }

/** No module: the class itself says where it belongs. The idea comes from Anvil. */
@ContributesBinding(AppScope::class)
@Inject class DbPlantRepository(val db: Database, private val prefix: String) : PlantRepository {
    override fun names() = listOf("$prefix Fern")
}

@DependencyGraph(AppScope::class)
interface AppGraph {
    val repository: PlantRepository
    val database: Database

    @DependencyGraph.Factory fun interface Factory { fun create(@Provides prefix: String): AppGraph }
}
