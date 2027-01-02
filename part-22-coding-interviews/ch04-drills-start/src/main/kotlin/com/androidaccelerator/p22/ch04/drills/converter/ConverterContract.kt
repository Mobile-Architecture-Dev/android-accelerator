package com.androidaccelerator.p22.ch04.drills.converter

import java.io.IOException
import java.math.BigDecimal
import kotlin.random.Random
import kotlinx.coroutines.delay

interface RatesApi {
    /** What one euro is worth, by currency. Contains EUR itself. Throws an IOException without a network. */
    suspend fun rates(): Map<String, BigDecimal>
}

data class Row(val code: String, val amount: String)
data class ConverterState(val rows: List<Row> = emptyList(), val isOld: Boolean = false)

class FakeRatesApi : RatesApi {
    override suspend fun rates(): Map<String, BigDecimal> {
        delay(200)
        if (Random.nextInt(10) == 0) throw IOException("No network")
        fun around(value: Double) = BigDecimal.valueOf(value * Random.nextDouble(0.995, 1.005))
        return mapOf("EUR" to BigDecimal.ONE, "USD" to around(1.17), "GBP" to around(0.87), "INR" to around(104.0), "JPY" to around(183.0))
    }
}
