package com.androidaccelerator.p19.ch03.pilot

fun Candidate.isFit(): Boolean = logicLines > uiLines && platformApis <= 3 && usersHurtIfBroken <= 3

fun Candidate.benefit(): Int = changesPerMonth * 12 + platformBugsPerYear

fun choosePilot(candidates: List<Candidate>): Candidate? = candidates
    .filter { it.isFit() }
    .sortedWith(compareByDescending<Candidate> { it.benefit() }.thenBy { it.logicLines + it.uiLines })
    .firstOrNull()

fun evaluate(before: Snapshot, after: Snapshot, limits: Limits = Limits()): Report {
    val savedPercent = (before.hoursPerFeature - after.hoursPerFeature) / before.hoursPerFeature * 100
    val iosShare = if (after.sharedChanges == 0) 0.0 else after.sharedChangesByIosTeam * 100.0 / after.sharedChanges
    val unstable = before.crashFreePercent - after.crashFreePercent > limits.maxCrashFreeDrop + 1e-9

    val reasons = buildList {
        if (unstable) add("crash-free")
        if (savedPercent < limits.minHoursSavedPercent) add("hours")
        if (after.iosBuildSeconds - before.iosBuildSeconds > limits.maxExtraBuildSeconds) add("build time")
        if (after.iosSizeMb - before.iosSizeMb > limits.maxExtraSizeMb) add("size")
        if (iosShare < limits.minIosSharePercent) add("iOS share")
    }
    val verdict = when {
        unstable -> Verdict.STOP
        reasons.isNotEmpty() -> Verdict.FIX_FIRST
        else -> Verdict.EXPAND
    }
    return Report(verdict, reasons)
}
