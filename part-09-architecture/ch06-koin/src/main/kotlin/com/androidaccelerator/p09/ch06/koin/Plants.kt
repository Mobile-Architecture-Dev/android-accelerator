package com.androidaccelerator.p09.ch06.koin

import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module

class Database
interface PlantRepository { fun names(): List<String> }
class DbPlantRepository(val db: Database) : PlantRepository { override fun names() = listOf("Fern") }
class PlantsPresenter(val repository: PlantRepository)
class PlantDetail(val db: Database, val plantId: Int)

/** No generated code: this is a map from types to lambdas, and it's filled while the app is running. */
val plantModule = module {
    singleOf(::Database)
    singleOf(::DbPlantRepository) bind PlantRepository::class
    factoryOf(::PlantsPresenter)
    single(named("api")) { "https://api.plants.example" }
    factory { (id: Int) -> PlantDetail(get(), id) }
}

/** Compiles without a complaint. Nobody has said where the database comes from. */
val brokenModule = module { singleOf(::DbPlantRepository) bind PlantRepository::class }
