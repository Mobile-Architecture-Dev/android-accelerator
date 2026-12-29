package com.androidaccelerator.p09.ch01.direction.data

import com.androidaccelerator.p09.ch01.direction.domain.PriceList

/** The detail points to the rule: this file imports `domain`. The other way round would be a bug. */
class CsvPriceList(csv: String) : PriceList {
    private val prices = csv.lines().associate { line -> line.split(";").let { it[0] to it[1].toInt() } }
    override fun centsFor(product: String): Int? = prices[product]
}
