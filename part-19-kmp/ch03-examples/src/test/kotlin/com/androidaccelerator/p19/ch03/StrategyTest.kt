package com.androidaccelerator.p19.ch03

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class StrategyTest {
    // An invented team: two native apps, strong in Kotlin and Swift, offline-first.
    private val options = listOf(
        Option("Native twice", mapOf("existing apps" to 5, "platform feel" to 5, "one behavior" to 1, "speed" to 2, "team" to 5)),
        Option("KMP, native UI", mapOf("existing apps" to 5, "platform feel" to 5, "one behavior" to 4, "speed" to 3, "team" to 4)),
        Option("KMP with CMP", mapOf("existing apps" to 4, "platform feel" to 3, "one behavior" to 5, "speed" to 4, "team" to 3)),
        Option("Flutter", mapOf("existing apps" to 2, "platform feel" to 3, "one behavior" to 5, "speed" to 5, "team" to 1)),
        Option("React Native", mapOf("existing apps" to 3, "platform feel" to 4, "one behavior" to 4, "speed" to 4, "team" to 2)),
    )

    @Test fun two_mature_apps_share_their_logic() {
        val ranking = rank(options, mapOf("existing apps" to 5, "platform feel" to 3, "one behavior" to 4, "speed" to 2, "team" to 4))
        println("two mature apps: $ranking")
        assertEquals("KMP, native UI", ranking.winner)
    }

    @Test fun a_startup_without_an_app_decides_differently() {
        val weights = mapOf("existing apps" to 0, "platform feel" to 1, "one behavior" to 3, "speed" to 5, "team" to 1)
        println("startup: ${rank(options, weights)}, shaky: ${shakyWeights(options, weights)}")
        assertEquals("Flutter", rank(options, weights).winner)
    }

    @Test fun a_close_result_says_which_weight_decides() {
        val weights = mapOf("existing apps" to 1, "platform feel" to 2, "one behavior" to 4, "speed" to 4, "team" to 2)
        println("close: ${rank(options, weights)}, shaky: ${shakyWeights(options, weights)}")
        assertTrue(shakyWeights(options, weights).isNotEmpty())
    }

    @Test fun a_feature_with_a_lot_of_ui_saves_little() {
        val sync = FeatureCost(logic = 40.0, ui = 10.0, bridge = 6.0)
        val settings = FeatureCost(logic = 4.0, ui = 30.0, bridge = 6.0)
        for ((name, cost) in mapOf("sync" to sync, "settings" to settings))
            println("$name: " + Sharing.entries.joinToString { "$it ${cost.hours(it)} h" })
        assertEquals(66.0, sync.hours(Sharing.LOGIC))
        assertTrue(settings.hours(Sharing.LOGIC) > settings.hours(Sharing.NOTHING)) // Sharing costs extra here.
    }
}
