package com.androidaccelerator.p09.ch06

import com.androidaccelerator.p09.ch06.dagger.DaggerAppComponent
import com.androidaccelerator.p09.ch06.dagger.Database
import com.androidaccelerator.p09.ch06.hand.AppContainer
import com.androidaccelerator.p09.ch06.hand.HiddenNeeds
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotSame
import kotlin.test.assertSame

class DaggerTest {
    private val app = DaggerAppComponent.create()

    @Test fun `by hand works too`() { val app = AppContainer(); assertEquals(app.plantsScreen().show(), app.plantsScreen().show()) }
    @Test fun `a locator only complains at runtime`() { assertFailsWith<NoSuchElementException> { HiddenNeeds().show() } }

    @Test fun `scoped means one per component, not one per app`() {
        Database.opened = 0
        assertSame(app.database(), app.database())
        assertNotSame(app.repository(), app.repository()) // 👈 no scope, so a new one each time
        assertNotSame(app.database(), DaggerAppComponent.create().database()) // 👈 @Singleton, and there are two
        assertEquals(2, Database.opened)
    }

    @Test fun `qualifiers, sets, and maps`() {
        assertEquals("https://img.plants.example", app.imageUrl())
        assertEquals(setOf("water", "light"), app.startTasks().map { it.run() }.toSet())
        assertEquals(mapOf("fern" to 3, "cactus" to 21), app.wateringDays())
    }

    @Test fun `lazy keeps, provider asks again`() {
        val house = app.greenhouse()
        assertSame(house.later.get(), house.later.get()); assertNotSame(house.eachTime.get(), house.eachTime.get())
    }

    @Test fun `half from the graph, half from the caller`() {
        val detail = app.detail().create(7)
        assertEquals(7, detail.plantId); assertSame(app.database(), detail.db)
    }

    @Test fun `a child component has a life of its own`() {
        val ada = app.users().create("ada"); val bob = app.users().create("bob")
        assertSame(ada.session(), ada.session()); assertNotSame(ada.session(), bob.session())
        assertEquals("bob", bob.session().user); assertSame(app.database(), ada.database())
    }
}
