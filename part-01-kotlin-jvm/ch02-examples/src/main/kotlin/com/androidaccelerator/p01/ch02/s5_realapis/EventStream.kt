package com.androidaccelerator.p01.ch02.s5_realapis

fun interface Observer<in E> {
    fun onEvent(event: E)
}

interface EventStream<out E> {
    fun observe(observer: Observer<E>)      // 👈 E inside an `in` type, in an `in` position
}
