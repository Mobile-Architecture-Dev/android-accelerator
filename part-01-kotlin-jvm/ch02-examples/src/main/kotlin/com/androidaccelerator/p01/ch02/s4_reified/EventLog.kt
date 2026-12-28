package com.androidaccelerator.p01.ch02.s4_reified

import kotlin.reflect.KClass

class EventLog(private val events: List<Any>) {
    fun <T : Any> ofType(type: KClass<T>): List<T> =          // the real work, not inlined
        events.filter { type.isInstance(it) }.map { type.java.cast(it) }

    inline fun <reified T : Any> ofType(): List<T> = ofType(T::class)   // 👈 thin wrapper
}
