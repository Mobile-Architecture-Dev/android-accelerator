package com.androidaccelerator.p13.ch04.twins

/** Compares a new screenshot with the approved one. */
class Differ(private val rules: Rules = Rules()) {

    // TODO: no golden, another size, noise, or a real change?
    fun compare(golden: Picture?, actual: Picture): Verdict =
        if (golden?.pixels.contentEquals(actual.pixels)) Verdict.Same else Verdict.Different(1.0, Box(0, 0, 0, 0))
}
