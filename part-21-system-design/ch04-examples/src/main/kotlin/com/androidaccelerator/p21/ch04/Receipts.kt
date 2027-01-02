package com.androidaccelerator.p21.ch04

/** One number per person instead of one receipt per message: "I've read everything up to 812." */
class Receipts(private val members: Set<String>) {
    private val readUpTo = members.associateWithTo(mutableMapOf()) { 0L }

    fun onRead(member: String, upTo: Long) {
        readUpTo.computeIfPresent(member) { _, old -> maxOf(old, upTo) }
    }

    fun readBy(sequence: Long): Int = readUpTo.values.count { it >= sequence }

    fun readByAll(sequence: Long): Boolean = readBy(sequence) == members.size
}
