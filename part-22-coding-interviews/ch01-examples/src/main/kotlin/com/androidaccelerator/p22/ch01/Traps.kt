package com.androidaccelerator.p22.ch01

import java.util.PriorityQueue

// ❌ Overflows: a huge positive minus a negative number becomes negative.
val brokenOrder = Comparator<Int> { a, b -> a - b }

// ✅ Nothing to overflow
val order: Comparator<Int> = naturalOrder()

/** Looks sorted, and isn't: only the first element of a heap is guaranteed. */
fun heapAsList(values: List<Int>): List<Int> = PriorityQueue(values).toList()

fun heapInOrder(values: List<Int>): List<Int> = PriorityQueue(values).let { heap -> generateSequence { heap.poll() }.toList() }
