package com.androidaccelerator.p09.ch08

/** A rule for old code: what's there may stay, nothing new comes in, and whoever cleans up lowers the bar. */
data class Verdict(val new: Set<String>, val fixed: Set<String>) { val passes get() = new.isEmpty() && fixed.isEmpty() }

fun ratchet(baseline: Set<String>, found: Set<String>) = Verdict(new = found - baseline, fixed = baseline - found)
