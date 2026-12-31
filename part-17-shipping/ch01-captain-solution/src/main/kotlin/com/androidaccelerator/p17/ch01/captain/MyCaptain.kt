package com.androidaccelerator.p17.ch01.captain

import kotlin.math.sqrt

class MyCaptain : Captain {
    override fun decide(look: Look): Order = when {
        look.halted -> Order.Wait("halted: a person decides, and not a robot")
        look.blocker != null -> Order.Halt(look.blocker)
        clearlyWorse(look.new, look.old) -> Order.Halt("crash rate ${look.new.crashRate}, before ${look.old.crashRate}")
        look.new.sessions < MIN_SESSIONS -> Order.Wait("only ${look.new.sessions} sessions: silence isn't health")
        look.hoursAtThisStep < MIN_HOURS -> Order.Wait("not a full day yet")
        look.percent == 100 -> Order.Done
        else -> Order.Raise(STEPS.first { it > look.percent })
    }

    /** At least 1.5 times as bad, and too much for chance. */
    private fun clearlyWorse(new: Health, old: Health): Boolean {
        if (new.sessions == 0 || old.sessions == 0 || new.crashRate < 1.5 * old.crashRate) return false
        val together = (new.crashed + old.crashed).toDouble() / (new.sessions + old.sessions)
        val noise = sqrt(together * (1 - together) * (1.0 / new.sessions + 1.0 / old.sessions))
        return noise > 0 && new.crashed >= 5 && (new.crashRate - old.crashRate) / noise > 3
    }
}
