package com.androidaccelerator.p09.ch06.hilt

import dagger.Module
import dagger.Provides
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Inject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [PlantModule::class])
object FakePlantModule { @Provides fun repository(): PlantRepository = object : PlantRepository { override fun names() = listOf("Plastic palm") } }

@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
class HiltTest {
    @get:Rule val hilt = HiltAndroidRule(this)
    @Inject lateinit var repository: PlantRepository
    @Before fun inject() = hilt.inject()

    @Test fun `the test replaces a module`() {
        assertEquals(listOf("Plastic palm"), repository.names())
        assertEquals(listOf("Plastic palm"), RuntimeEnvironment.getApplication().plantRepository().names())
    }

    @Test fun `scopes and rotation`() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        val before = controller.get(); val visit = before.visit; val plants = before.plants
        controller.recreate()
        assertNotSame(before, controller.get())
        assertSame(visit, controller.get().visit); assertSame(plants, controller.get().plants)
        assertSame(plants.undo, plants.sameUndo); assertSame(visit, plants.visit)
        println("SUPER ${MainActivity::class.java.superclass?.name}")
    }
}
