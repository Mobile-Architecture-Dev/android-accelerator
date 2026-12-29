package com.androidaccelerator.p09.ch06.koin

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertFailsWith
import kotlin.test.assertNotSame
import kotlin.test.assertSame
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.core.error.InstanceCreationException
import org.koin.core.parameter.parametersOf
import org.koin.core.qualifier.named
import org.koin.dsl.koinApplication
import org.koin.test.verify.definition
import org.koin.test.verify.injectedParameters
import org.koin.test.verify.verify

@OptIn(KoinExperimentalAPI::class)
class KoinTest {
    private val koin = koinApplication { modules(plantModule) }.koin

    @Test fun `single, factory, named, and parameters`() {
        assertSame(koin.get<PlantRepository>(), koin.get<PlantRepository>())
        assertNotSame(koin.get<PlantsPresenter>(), koin.get<PlantsPresenter>())
        assertEquals("https://api.plants.example", koin.get<String>(named("api")))
        assertEquals(7, koin.get<PlantDetail> { parametersOf(7) }.plantId)
    }

    @Test fun `the mistake waits until someone asks`() {
        val broken = koinApplication { modules(brokenModule) }.koin // 👈 starts, no problem
        val e = assertFailsWith<InstanceCreationException> { broken.get<PlantRepository>() }
        println("KOIN " + e.message + " <- " + e.cause?.message)
    }

    @Test fun `verify finds it in a test`() {
        plantModule.verify(injections = injectedParameters(definition<PlantDetail>(Int::class)))
        assertFails { brokenModule.verify() }
    }
}
