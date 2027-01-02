package com.androidaccelerator.p19.ch03

/** What sharing saves. All numbers are hours, for one feature on two platforms. */
data class FeatureCost(val logic: Double, val ui: Double, val bridge: Double)

enum class Sharing { NOTHING, LOGIC, LOGIC_AND_UI }

fun FeatureCost.hours(sharing: Sharing): Double = when (sharing) {
    Sharing.NOTHING -> 2 * logic + 2 * ui
    Sharing.LOGIC -> logic + bridge + 2 * ui
    Sharing.LOGIC_AND_UI -> logic + ui + bridge
}
