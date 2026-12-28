package com.androidaccelerator.p01.ch01.s5_sequences

data class OrderRow(val id: String, val total: Int)

fun firstLargeIds(orders: List<OrderRow>): List<String> =
    orders.filter { it.total > 100 }    // builds a list
        .map { it.id }                  // builds another list
        .take(20)                       // throws nearly all of it away

fun firstLargeIdsLazy(orders: List<OrderRow>): List<String> =
    orders.asSequence()                 // 👈 lazy from here
        .filter { it.total > 100 }
        .map { it.id }
        .take(20)
        .toList()                       // 👈 terminal: work happens now
