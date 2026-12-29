package com.androidaccelerator.p09.ch06.dagger

import dagger.Binds
import dagger.BindsInstance
import dagger.Component
import dagger.Lazy
import dagger.Module
import dagger.Provides
import dagger.Subcomponent
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.multibindings.IntoSet
import dagger.multibindings.StringKey
import dagger.multibindings.IntoMap
import javax.inject.Inject
import javax.inject.Provider
import javax.inject.Qualifier
import javax.inject.Scope
import javax.inject.Singleton

@Singleton class Database @Inject constructor() { init { opened++ }; companion object { var opened = 0 } }

interface PlantRepository { fun names(): List<String> }
class DbPlantRepository @Inject constructor(val db: Database) : PlantRepository { override fun names() = listOf("Fern") }

/** Two strings, two meanings. The type alone isn't enough, so a qualifier becomes part of the key. */
@Qualifier annotation class ApiUrl
@Qualifier annotation class ImageUrl

@Module
abstract class PlantModule {
    /** @Binds: "if someone wants the interface, take this class". Abstract, and there's no code to run. */
    @Binds abstract fun repository(real: DbPlantRepository): PlantRepository

    @Binds @IntoSet abstract fun water(task: WaterCheck): StartTask
    @Binds @IntoSet abstract fun light(task: LightCheck): StartTask

    companion object {
        /** @Provides: "run this". For what you can't build with a constructor call alone. */
        @Provides @ApiUrl fun api() = "https://api.plants.example"
        @Provides @ImageUrl fun images(@ApiUrl api: String) = api.replace("api", "img")
        @Provides @IntoMap @StringKey("fern") fun fern(): Int = 3
        @Provides @IntoMap @StringKey("cactus") fun cactus(): Int = 21
    }
}

fun interface StartTask { fun run(): String }
class WaterCheck @Inject constructor() : StartTask { override fun run() = "water" }
class LightCheck @Inject constructor() : StartTask { override fun run() = "light" }

/** Assisted injection: the database comes from the graph, and the id from whoever opens the screen. */
class PlantDetail @AssistedInject constructor(val db: Database, @Assisted val plantId: Int) {
    @AssistedFactory interface Factory { fun create(plantId: Int): PlantDetail }
}

class Greenhouse @Inject constructor(
    val now: PlantRepository,
    val later: Lazy<PlantRepository>,     // 👈 built at the first get(), and then always the same
    val eachTime: Provider<PlantRepository>, // 👈 asks the graph again, each time
)

@Scope annotation class LoggedIn
@LoggedIn class Session @Inject constructor(val user: String)

@LoggedIn
@Subcomponent
interface UserComponent {
    fun session(): Session
    fun database(): Database // 👈 a child sees everything that its parent has
    @Subcomponent.Factory interface Factory { fun create(@BindsInstance user: String): UserComponent }
}

@Singleton
@Component(modules = [PlantModule::class])
interface AppComponent {
    fun database(): Database
    fun repository(): PlantRepository
    fun greenhouse(): Greenhouse
    fun startTasks(): Set<@JvmSuppressWildcards StartTask>
    fun wateringDays(): Map<String, Int>
    @ImageUrl fun imageUrl(): String
    fun detail(): PlantDetail.Factory
    fun users(): UserComponent.Factory
}
