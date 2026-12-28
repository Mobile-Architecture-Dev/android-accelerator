package com.androidaccelerator.p01.ch06

import java.lang.ref.Reference

/** Asks for a GC a few times. For tests and demos only: never do this in app code. */
fun wasCollected(ref: Reference<*>): Boolean {
    repeat(20) {
        System.gc()
        if (ref.refersTo(null)) return true
        Thread.sleep(20)
    }
    return false
}
