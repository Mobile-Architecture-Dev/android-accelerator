package com.androidaccelerator.p01.ch03.s3_inline

class Tracer(private val sink: (String) -> Unit) {
    inline fun <T> trace(name: String, block: () -> T): T {     // small: safe to copy
        begin(name)
        try { return block() } finally { end(name) }
    }

    @PublishedApi internal fun begin(name: String) { sink("> $name") }  // 👈 big work goes here
    @PublishedApi internal fun end(name: String) { sink("< $name") }
}
