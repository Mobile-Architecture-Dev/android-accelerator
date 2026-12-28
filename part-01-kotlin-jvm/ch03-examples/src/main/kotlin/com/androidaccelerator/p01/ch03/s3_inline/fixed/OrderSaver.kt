package com.androidaccelerator.p01.ch03.s3_inline.fixed

import com.androidaccelerator.p01.ch03.s3_inline.Database

inline fun <T> Database.inTransaction(block: () -> T): T {
    begin()
    var failed = false
    try {
        return block()
    } catch (e: Throwable) {
        failed = true
        throw e
    } finally {
        if (failed) rollback() else commit()    // 👈 runs for `return` too
    }
}

fun saveOrder(db: Database, items: List<String>) {
    db.inTransaction {
        if (items.isEmpty()) return
        db.log += "insert ${items.size} items"
    }
}
