package com.androidaccelerator.p13.ch05.office

data class Run(val test: String, val commit: String, val passed: Boolean, val day: Int)

enum class Health {
    HEALTHY,
    /** Red and green with the same code. */
    FLAKY,
    /** Always red with the newest code. Somebody has broken something. */
    BROKEN,
}

data class Ticket(val test: String, val owner: String, val dueDay: Int)

data class Rules(
    /** This many red runs in a row with the same code, and it isn't bad luck any more. */
    val redMeansBroken: Int = 3,
    /** This many green runs in a row, and the test may go back. */
    val greenMeansCured: Int = 20,
    /** Repaired or deleted by then. */
    val daysToRepair: Int = 14,
)
