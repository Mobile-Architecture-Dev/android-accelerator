package com.androidaccelerator.p09.ch07.app

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.verify.assertFalse
import com.lemonappdev.konsist.api.verify.assertTrue
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class BoundariesTest {
    private val part = File("..").canonicalFile

    @Test fun `the parts find each other`() = runTest {
        val app = App(); app.product.buy("lamp")
        assertEquals("Cart: lamp", app.screen); assertEquals(1, app.badge.first())
    }

    @Test fun `only the app may depend on an impl module`() {
        val sinners = part.listFiles()!!.filter { it.name.startsWith("ch07-shop-") && it.name != "ch07-shop-app" }
            .filter { "-impl\"" in File(it, "build.gradle.kts").readText() }.map { it.name }
        assertEquals(emptyList(), sinners)
    }

    @Test fun `Konsist, api modules hold contracts, and no classes that do something`() {
        Konsist.scopeFromDirectory("part-09-architecture/ch07-shop-cart-api/src/main").classes()
            .assertTrue { it.hasDataModifier || it.hasSealedModifier }
    }

    @Test fun `Konsist, nobody imports the inside of the cart`() {
        Konsist.scopeFromDirectory("part-09-architecture/ch07-shop-product/src/main").imports
            .assertFalse { ".impl." in it.name }
    }
}
