package com.androidaccelerator.p21.ch06.trip

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class KeeperTest {
    private val keeper: TripKeeper = Keeper(Trip("t1", version = 1, phase = Phase.SEARCHING))

    private fun driverComes() = keeper.onEvent("t1", 2, Phase.DRIVER_COMING, "Lea")

    @Test fun `a driver was found`() {
        driverComes()
        assertEquals(Phase.DRIVER_COMING, keeper.screen.phase)
        assertEquals("Lea", keeper.screen.driver)
    }

    @Test fun `a late event doesn't turn back time`() {
        driverComes()
        keeper.onEvent("t1", 3, Phase.DRIVER_HERE)
        keeper.onEvent("t1", 2, Phase.DRIVER_COMING, "Lea")
        assertEquals(Phase.DRIVER_HERE, keeper.screen.phase)
    }

    @Test fun `the driver stays, even if the event doesn't mention them`() {
        driverComes()
        keeper.onEvent("t1", 3, Phase.DRIVER_HERE)
        assertEquals("Lea", keeper.screen.driver)
    }

    @Test fun `something is missing, so the app asks`() {
        driverComes()
        keeper.onEvent("t1", 5, Phase.RIDING)
        assertTrue(keeper.needsRefresh)
        assertEquals(Phase.DRIVER_COMING, keeper.screen.phase)
        keeper.onSnapshot(Trip("t1", 5, Phase.RIDING, "Lea"))
        assertFalse(keeper.needsRefresh)
        assertEquals(Phase.RIDING, keeper.screen.phase)
    }

    @Test fun `yesterday's trip doesn't matter any more`() {
        driverComes()
        keeper.onEvent("t0", 99, Phase.FINISHED)
        assertEquals(Phase.DRIVER_COMING, keeper.screen.phase)
        assertFalse(keeper.needsRefresh)
    }

    @Test fun `canceling is a wish, and not a fact`() {
        driverComes()
        keeper.onUserWants(Wish.CANCEL)
        assertEquals(Phase.DRIVER_COMING, keeper.screen.phase)
        assertTrue(keeper.screen.canceling)
        assertFalse(keeper.screen.canCancel)
        keeper.onEvent("t1", 3, Phase.CANCELED)
        assertEquals(Phase.CANCELED, keeper.screen.phase)
        assertFalse(keeper.screen.canceling)
    }

    @Test fun `a no brings the button back, with a reason`() {
        driverComes()
        keeper.onUserWants(Wish.CANCEL)
        keeper.onRefused(Wish.CANCEL, "The driver is already here")
        assertTrue(keeper.screen.canCancel)
        assertEquals("The driver is already here", keeper.screen.problem)
    }

    @Test fun `during the ride, nobody can cancel`() {
        driverComes()
        keeper.onUserWants(Wish.CANCEL)
        keeper.onSnapshot(Trip("t1", 4, Phase.RIDING, "Lea"))
        assertFalse(keeper.screen.canceling)
        assertFalse(keeper.screen.canCancel)
    }

    @Test fun `the map only follows the driver if there is something to follow`() {
        assertFalse(keeper.screen.trackDriver)
        driverComes()
        assertTrue(keeper.screen.trackDriver)
        keeper.onSnapshot(Trip("t1", 9, Phase.FINISHED, "Lea"))
        assertFalse(keeper.screen.trackDriver)
    }
}
