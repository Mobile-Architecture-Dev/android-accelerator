package com.androidaccelerator.p01.ch05.s3_locks

import java.util.concurrent.TimeUnit
import java.util.concurrent.locks.ReentrantLock
import java.util.concurrent.locks.ReentrantReadWriteLock
import kotlin.concurrent.read
import kotlin.concurrent.withLock
import kotlin.concurrent.write

class PriceTable {
    private val lock = ReentrantReadWriteLock()
    private val prices = mutableMapOf<String, Long>()

    fun priceOf(sku: String): Long? = lock.read { prices[sku] }     // many readers at once
    fun update(sku: String, cents: Long) = lock.write { prices[sku] = cents }   // one writer, alone
}

class Printer {
    private val lock = ReentrantLock()

    fun print(page: () -> Unit) = lock.withLock(page)

    /** Returns false if the printer stays busy for too long. */
    fun tryPrint(waitMs: Long, page: () -> Unit): Boolean {
        if (!lock.tryLock(waitMs, TimeUnit.MILLISECONDS)) return false
        try { page() } finally { lock.unlock() }
        return true
    }
}
