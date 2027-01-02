package com.androidaccelerator.p20.ch01

data class Usage(
    val usersPerDay: Int,
    val requestsPerUser: Double,
    val tokensIn: Int,
    val tokensOut: Int,
)

/** Prices in dollars for a million tokens. They change often, so they're a parameter. */
data class Price(val perMillionIn: Double, val perMillionOut: Double)

/** [onDeviceShare]: the part of the requests that the phone answers itself, from 0 to 1. */
fun dollarsPerMonth(usage: Usage, price: Price, onDeviceShare: Double = 0.0): Double {
    val requests = usage.usersPerDay * usage.requestsPerUser * 30 * (1 - onDeviceShare)
    return requests * (usage.tokensIn * price.perMillionIn + usage.tokensOut * price.perMillionOut) / 1_000_000
}
