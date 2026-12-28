package com.androidaccelerator.p01.ch06.s3_roots

/** An app-wide event source. The object is reachable from a static field, so it never goes away. */
object CartEvents {
    private val listeners = mutableListOf<() -> Unit>()
    fun add(listener: () -> Unit) { listeners += listener }
    fun remove(listener: () -> Unit) { listeners -= listener }
    fun changed() = listeners.toList().forEach { it() }
    val count get() = listeners.size
}

class Log { fun line(text: String) = println(text) }
