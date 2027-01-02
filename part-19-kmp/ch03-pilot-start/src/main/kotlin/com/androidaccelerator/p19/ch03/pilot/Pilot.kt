package com.androidaccelerator.p19.ch03.pilot

/** TODO 1: fit for a first pilot: more logic than UI, at most 3 platform APIs, and a risk of at most 3. */
fun Candidate.isFit(): Boolean = true

/** TODO 2: what sharing would bring: changes each month, plus bugs that only one platform had. */
fun Candidate.benefit(): Int = 0

/** TODO 3: the fit candidate with the largest benefit. With a tie, the smaller one. Null if none fits. */
fun choosePilot(candidates: List<Candidate>): Candidate? = candidates.firstOrNull()

/**
 * TODO 4: compare the two snapshots with the limits that you wrote down before.
 * A worse crash rate means STOP. Any other missed limit means FIX_FIRST. None means EXPAND.
 * Each missed limit adds one reason: "crash-free", "hours", "build time", "size", "iOS share".
 */
fun evaluate(before: Snapshot, after: Snapshot, limits: Limits = Limits()): Report =
    Report(Verdict.EXPAND, emptyList())
