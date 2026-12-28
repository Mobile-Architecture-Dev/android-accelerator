package com.androidaccelerator.p01.ch03.s3_inline.buggy

import com.androidaccelerator.p01.ch03.s3_inline.Database

inline fun <T> Database.inTransaction(block: () -> T): T {
    begin()
    try {
        val result = block()
        commit()
        return result
    } catch (e: Exception) {
        rollback()
        throw e
    }
}

fun saveOrder(db: Database, items: List<String>) {
    db.inTransaction {
        if (items.isEmpty()) return             // nothing to save
        db.log += "insert ${items.size} items"
    }
}
