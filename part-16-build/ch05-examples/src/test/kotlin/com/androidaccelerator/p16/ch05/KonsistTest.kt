package com.androidaccelerator.p16.ch05

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.architecture.KoArchitectureCreator.assertArchitecture
import com.lemonappdev.konsist.api.architecture.Layer
import com.lemonappdev.konsist.api.container.KoScope
import com.lemonappdev.konsist.api.ext.list.withNameEndingWith
import com.lemonappdev.konsist.api.verify.assertFalse
import com.lemonappdev.konsist.api.verify.assertTrue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

/** The same rules for two shops: one tidy, one messy. Konsist reads the source files, nothing is compiled. */
class KonsistTest {
    private fun shop(name: String) = Konsist.scopeFromDirectory("part-16-build/ch05-examples/shops/$name")

    private fun KoScope.respectsTheLayers() = assertArchitecture {
        val domain = Layer("domain", "shop.domain..")
        val data = Layer("data", "shop.data..")
        val ui = Layer("ui", "shop.ui..")
        domain.dependsOnNothing()
        data.dependsOn(domain)
        ui.dependsOn(domain)
    }

    private fun KoScope.useCasesAreNamedLikeOne() = classes()
        .filter { it.resideInPackage("shop.domain..") }
        .assertTrue { it.hasNameEndingWith("UseCase") }

    private fun KoScope.nobodyWritesTheDataPackageInFull() = classes()
        .withNameEndingWith("ViewModel")
        .assertFalse { "shop.data." in it.text }

    @Test fun `the tidy shop passes`() {
        shop("tidy").respectsTheLayers()
        shop("tidy").useCasesAreNamedLikeOne()
        shop("tidy").nobodyWritesTheDataPackageInFull()
    }

    @Test fun `the kernel may not know the edge`() {
        val error = assertFailsWith<Throwable> { shop("messy").respectsTheLayers() }
        assertContains(error.message!!, "PlaceOrder.kt")
    }

    @Test fun `a name is a rule too`() {
        val error = assertFailsWith<Throwable> { shop("messy").useCasesAreNamedLikeOne() }
        assertContains(error.message!!, "PlaceOrder")
    }

    /** The layer check looks at imports. A name written in full slips through, so it needs a rule of its own. */
    @Test fun `no import does not mean no dependency`() {
        val layers = assertFailsWith<Throwable> { shop("messy").respectsTheLayers() }
        assertFalse("OrderViewModel" in layers.message!!, "The layer check doesn't see it")
        assertFailsWith<Throwable> { shop("messy").nobodyWritesTheDataPackageInFull() }
    }
}
