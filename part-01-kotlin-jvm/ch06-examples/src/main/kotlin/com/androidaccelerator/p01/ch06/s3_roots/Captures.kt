package com.androidaccelerator.p01.ch06.s3_roots

class Checkout(private val log: Log) {
    private val receipt = ByteArray(1_000_000)

    /** `log` is a property, so the lambda needs `this` to read it. */
    fun heavyCallback(): () -> Unit = { log.line("paid") }

    /** The lambda captures only the Log. */
    fun lightCallback(): () -> Unit {
        val log = log
        return { log.line("paid") }
    }

    inner class InnerTask                 // holds a hidden reference to its Checkout
    class NestedTask                      // doesn't
}
