package com.androidaccelerator.p22.ch06.gauntlet.pr09

import java.math.BigDecimal
import java.math.RoundingMode
/**
 * PR 9: "10% off. Includes a test for a 10.00 article, it's green."
 */
/** [price] as the backend sends it, for example "19.99". Returns the new price, also as a text. */
fun tenPercentOff(price: String): String =
    (BigDecimal(price) * BigDecimal("0.9")).setScale(2, RoundingMode.HALF_UP).toPlainString() // 👈 say how it's rounded
