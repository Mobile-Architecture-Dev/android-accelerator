package com.androidaccelerator.p09.ch06.diy

fun interface Provider<T> { fun get(): T }

/** Asks the real provider once, and then always gives the same answer. Also when 32 threads come at the same time. */
class DoubleCheck<T> private constructor(private var source: Provider<T>?) : Provider<T> {
    // TODO 1: ask once, remember, and forget the source. Then think of the 32 threads
    override fun get(): T = source!!.get()

    companion object {
        fun <T> of(source: Provider<T>): Provider<T> = DoubleCheck(source)
    }
}
