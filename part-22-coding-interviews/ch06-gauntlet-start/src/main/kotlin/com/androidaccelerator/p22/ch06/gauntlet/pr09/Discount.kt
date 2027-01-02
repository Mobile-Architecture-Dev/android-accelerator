package com.androidaccelerator.p22.ch06.gauntlet.pr09

/**
 * PR 9: "10% off. Includes a test for a 10.00 article, it's green."
 */
/** [price] as the backend sends it, for example "19.99". Returns the new price, also as a text. */
fun tenPercentOff(price: String): String = (price.toDouble() * 0.9).toString()
