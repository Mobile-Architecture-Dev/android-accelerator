package com.androidaccelerator.p14.ch02.opening

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import com.androidaccelerator.p14.ch02.opening.Stage.*
import kotlin.test.assertContains
import kotlin.test.assertFailsWith

class OpeningTest {
    private val manager: Manager = OpeningManager()

    @Test fun `the doors don't wait for the ads`() {
        val plan = manager.plan(listOf(Task("crash reporter", 5, BEFORE_DOORS, mainThread = true), Task("ads", 80, WHEN_IDLE)), workers = 2)
        assertEquals(5, plan.doorsOpenAt)
        assertTrue(plan["ads"].startMs >= 5)
    }

    @Test fun `helpers work at the same time`() {
        val plan = manager.plan(listOf(Task("menu", 50, BEFORE_DOORS), Task("settings", 40, BEFORE_DOORS)), workers = 2)
        assertEquals(50, plan.doorsOpenAt)
    }

    @Test fun `two helpers can't do three things at once`() {
        val plan = manager.plan(List(3) { Task("t$it", 10, BEFORE_DOORS) }, workers = 2)
        assertEquals(20, plan.doorsOpenAt)
    }

    @Test fun `some things only the boss may do`() {
        val plan = manager.plan(List(3) { Task("t$it", 10, BEFORE_DOORS, mainThread = true) }, workers = 8)
        assertEquals(30, plan.doorsOpenAt)
        assertTrue(plan.slots.all { it.mainThread })
    }

    @Test fun `first the flour, then the bread`() {
        val plan = manager.plan(
            listOf(Task("bread", 30, BEFORE_DOORS, needs = listOf("flour")), Task("flour", 20, BEFORE_DOORS), Task("coffee", 5, BEFORE_DOORS)), workers = 2,
        )
        assertEquals(20, plan["bread"].startMs)
        assertEquals(50, plan.doorsOpenAt)
    }

    @Test fun `the critical path is a chain and not a sum`() {
        val tasks = listOf(
            Task("config", 30, BEFORE_DOORS), Task("login", 40, BEFORE_DOORS, needs = listOf("config")),
            Task("menu", 60, BEFORE_DOORS), Task("ads", 500, WHEN_IDLE),
        )
        assertEquals(listOf("config", "login"), manager.criticalPath(tasks))
    }

    @Test fun `a circle has a name`() {
        val tasks = listOf(Task("a", 1, BEFORE_DOORS, needs = listOf("b")), Task("b", 1, BEFORE_DOORS, needs = listOf("a")))
        assertContains(assertFailsWith<BadPlan> { manager.plan(tasks, 2) }.message!!, "a -> b -> a")
    }

    @Test fun `nobody needs something from later, and nobody needs a stranger`() {
        val later = listOf(Task("menu", 1, BEFORE_DOORS, needs = listOf("ads")), Task("ads", 1, WHEN_IDLE))
        assertContains(assertFailsWith<BadPlan> { manager.plan(later, 2) }.message!!, "later")
        assertContains(assertFailsWith<BadPlan> { manager.plan(listOf(Task("menu", 1, BEFORE_DOORS, needs = listOf("ghost"))), 2) }.message!!, "ghost")
    }
}
