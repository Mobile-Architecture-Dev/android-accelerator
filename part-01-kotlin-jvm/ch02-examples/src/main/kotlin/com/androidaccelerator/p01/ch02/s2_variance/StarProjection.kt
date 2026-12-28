package com.androidaccelerator.p01.ch02.s2_variance

fun describe(items: List<*>): String =
    "${items.size} items, first: ${items.firstOrNull()}"     // elements are Any?

fun clearAll(lists: List<MutableList<*>>) {
    lists.forEach { it.clear() }    // clear() doesn't mention the type, so it's allowed
}
