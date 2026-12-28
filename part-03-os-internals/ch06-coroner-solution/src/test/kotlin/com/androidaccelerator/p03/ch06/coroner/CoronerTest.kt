package com.androidaccelerator.p03.ch06.coroner

import android.app.ApplicationExitInfo.*
import android.os.Bundle
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class CoronerTest {
    private fun verdict(reason: Int, status: Int = 0, description: String = "") = Death(1, reason, status, description = description).verdict()

    @Test fun step1_our_bugs() = listOf(REASON_CRASH, REASON_CRASH_NATIVE, REASON_ANR).forEach { assertEquals(Verdict.OUR_BUG, verdict(it)) }

    @Test fun step1_the_system_and_the_user() {
        assertEquals(Verdict.SYSTEM_NEEDED_ROOM, verdict(REASON_LOW_MEMORY))
        assertEquals(Verdict.SYSTEM_NEEDED_ROOM, verdict(REASON_SIGNALED, status = 9))
        assertEquals(Verdict.OTHER, verdict(REASON_SIGNALED, status = 15))
        assertEquals(Verdict.USER, verdict(REASON_USER_REQUESTED))
        assertEquals(Verdict.UPDATE, verdict(REASON_PACKAGE_UPDATED))
    }

    @Test fun step1_the_memory_limiter_of_android_17() {
        assertEquals(Verdict.TOO_MUCH_MEMORY, verdict(17))
        assertEquals(Verdict.TOO_MUCH_MEMORY, verdict(REASON_OTHER, description = "MemoryLimiter:AnonSwap, 2100 MB"))
        assertEquals(Verdict.OTHER, verdict(REASON_OTHER))
    }

    @Test fun step2_each_death_is_reported_once() {
        val notebook = object : Notebook { override var lastSeen = 0L }
        val old = listOf(Death(20, REASON_ANR), Death(10, REASON_CRASH))
        assertEquals(listOf(10L, 20L), Coroner(notebook).newDeaths(old).map { it.time })
        assertEquals(emptyList<Death>(), Coroner(notebook).newDeaths(old))
        assertEquals(listOf(30L), Coroner(notebook).newDeaths(listOf(Death(30, REASON_ANR)) + old).map { it.time })
    }

    @Test fun step3_a_new_process_with_old_state() = assertEquals(Arrival.BACK_FROM_THE_DEAD, ReturnWatcher().onActivityCreated(hasSavedState = true))

    @Test fun step3_a_rotation_is_something_else() {
        val watcher = ReturnWatcher()
        assertEquals(Arrival.FRESH, watcher.onActivityCreated(hasSavedState = false))
        assertEquals(Arrival.SAME_PROCESS, watcher.onActivityCreated(hasSavedState = true))
    }

    @Test fun it_works_in_the_app() {
        Robolectric.buildActivity(MainActivity::class.java).create(Bundle())
        assertEquals(listOf(Arrival.BACK_FROM_THE_DEAD), (RuntimeEnvironment.getApplication() as CoronerApp).arrivals)
    }
}
