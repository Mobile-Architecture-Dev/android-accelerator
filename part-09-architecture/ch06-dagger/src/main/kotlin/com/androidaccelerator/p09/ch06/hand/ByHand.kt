package com.androidaccelerator.p09.ch06.hand

class Clock(val now: () -> Long = System::currentTimeMillis)
class Database { val opened = ++count; companion object { var count = 0 } }
class PlantRepository(private val db: Database, private val clock: Clock) { fun names() = listOf("Fern #${db.opened}") }
class PlantsScreen(private val repository: PlantRepository) { fun show() = repository.names().joinToString() }

/** ❌ Service locator: the class fetches its things itself. From the outside, nobody can see what it needs. */
object Locator { val things = mutableMapOf<Class<*>, Any>(); inline fun <reified T> get() = things.getValue(T::class.java) as T }
class HiddenNeeds { fun show() = Locator.get<PlantRepository>().names().joinToString() }

/** ✅ DI without a framework: one class that knows everybody. This is the file that Dagger writes for you. */
class AppContainer(private val clock: Clock = Clock()) {
    private val database by lazy { Database() }                  // one for the whole app
    private val repository get() = PlantRepository(database, clock) // a new one each time
    fun plantsScreen() = PlantsScreen(repository)
}
