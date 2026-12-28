package com.androidaccelerator.p01.ch02.s1_generics

interface HasId { val id: String }
interface HasTimestamp { val updatedAtMs: Long }

data class Message(
    override val id: String,
    override val updatedAtMs: Long,
) : HasId, HasTimestamp

fun <T : Comparable<T>> List<T>.isSortedAscending(): Boolean =
    zipWithNext().all { (a, b) -> a <= b }

fun <T> mergeNewest(local: List<T>, remote: List<T>): List<T>
    where T : HasId, T : HasTimestamp =
    (local + remote)
        .groupBy { it.id }
        .map { (_, versions) -> versions.maxBy { it.updatedAtMs } }
