package com.androidaccelerator.p01.ch02.s1_generics

class Cached<T>(val value: T, private val savedAtMs: Long) {
    fun isFresh(nowMs: Long, maxAgeMs: Long): Boolean = nowMs - savedAtMs <= maxAgeMs
}

fun <T> Cached<T>.valueOr(fallback: T, nowMs: Long, maxAgeMs: Long): T =
    if (isFresh(nowMs, maxAgeMs)) value else fallback
