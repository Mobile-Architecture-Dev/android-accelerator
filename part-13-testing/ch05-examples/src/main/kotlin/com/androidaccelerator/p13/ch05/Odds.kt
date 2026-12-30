package com.androidaccelerator.p13.ch05

import kotlin.math.ceil
import kotlin.math.ln
import kotlin.math.pow

/** How often is the whole build green, if every test fails for no reason with a chance of [flake]? */
fun greenBuilds(tests: Int, flake: Double, attempts: Int = 1): Double = (1 - flake.pow(attempts)).pow(tests)

/** How many runs until I've seen a flaky test fail, with a certainty of [sure]? */
fun runsToCatch(flake: Double, sure: Double = 0.95): Int = ceil(ln(1 - sure) / ln(1 - flake)).toInt()
