package com.androidaccelerator.p19.ch03.pilot

/** A module that could go first. Sizes are in lines of code. */
data class Candidate(
    val name: String,
    val logicLines: Int,
    val uiLines: Int,
    val platformApis: Int,
    val changesPerMonth: Int,
    val platformBugsPerYear: Int,
    val usersHurtIfBroken: Int, // 1 (nobody notices) to 5 (nobody can pay)
)

/** What you measure before the pilot, and again after it. */
data class Snapshot(
    val hoursPerFeature: Double,
    val crashFreePercent: Double,
    val iosBuildSeconds: Int,
    val iosSizeMb: Double,
    val sharedChangesByIosTeam: Int,
    val sharedChanges: Int,
)

data class Limits(
    val minHoursSavedPercent: Int = 20,
    val maxCrashFreeDrop: Double = 0.1,
    val maxExtraBuildSeconds: Int = 60,
    val maxExtraSizeMb: Double = 5.0,
    val minIosSharePercent: Int = 20,
)

enum class Verdict { EXPAND, FIX_FIRST, STOP }

data class Report(val verdict: Verdict, val reasons: List<String>)
