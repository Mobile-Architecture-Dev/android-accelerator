package com.androidaccelerator.p19.ch03.pilot

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PilotTest {
    private val checkout = Candidate("checkout", 6000, 2000, 2, 9, 12, usersHurtIfBroken = 5)
    private val settings = Candidate("settings", 300, 2500, 1, 2, 1, usersHurtIfBroken = 2)
    private val camera = Candidate("camera", 4000, 1000, 14, 5, 9, usersHurtIfBroken = 3)
    private val prices = Candidate("price rules", 1800, 0, 0, 4, 11, usersHurtIfBroken = 3)
    private val search = Candidate("search filters", 1200, 400, 1, 3, 4, usersHurtIfBroken = 2)

    private val before = Snapshot(50.0, 99.8, 180, 60.0, 0, 0)
    private val good = Snapshot(36.0, 99.8, 220, 63.0, 12, 40)

    @Test fun the_riskiest_module_does_not_go_first() =
        assertEquals("price rules", choosePilot(listOf(checkout, prices, search))?.name)

    @Test fun a_module_full_of_ui_or_platform_apis_is_no_pilot() =
        assertEquals("search filters", choosePilot(listOf(settings, camera, search))?.name)

    @Test fun with_the_same_benefit_the_smaller_one_wins() {
        val small = prices.copy(name = "small", logicLines = 900)
        assertEquals("small", choosePilot(listOf(prices, small))?.name)
    }

    @Test fun without_a_fit_module_there_is_no_pilot() = assertNull(choosePilot(listOf(checkout, settings, camera)))

    @Test fun a_good_pilot_grows() = assertEquals(Report(Verdict.EXPAND, emptyList()), evaluate(before, good))

    @Test fun more_crashes_stop_the_pilot_even_if_it_saves_time() =
        assertEquals(Report(Verdict.STOP, listOf("crash-free")), evaluate(before, good.copy(crashFreePercent = 99.5)))

    @Test fun a_slow_build_and_a_large_app_are_fixed_first() {
        val after = good.copy(iosBuildSeconds = 300, iosSizeMb = 72.0)
        assertEquals(Report(Verdict.FIX_FIRST, listOf("build time", "size")), evaluate(before, after))
    }

    @Test fun shared_code_that_only_android_touches_is_a_warning() {
        val after = good.copy(sharedChangesByIosTeam = 2)
        assertEquals(Report(Verdict.FIX_FIRST, listOf("iOS share")), evaluate(before, after))
    }

    @Test fun a_limit_that_is_met_exactly_is_met() {
        val after = Snapshot(40.0, 99.7, 240, 65.0, 8, 40)
        assertEquals(Verdict.EXPAND, evaluate(before, after).verdict)
    }
}
