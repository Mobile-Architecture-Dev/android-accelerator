package com.androidaccelerator.p17.ch01.captain

/** Looks at one number, and at nothing else. */
class MyCaptain : Captain {
    override fun decide(look: Look): Order =
        if (look.new.crashRate <= 0.01) Order.Raise(STEPS.firstOrNull { it > look.percent } ?: 100)
        else Order.Halt("crash rate ${look.new.crashRate}")
}
