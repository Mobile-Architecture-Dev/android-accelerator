package com.androidaccelerator.p01.ch02.s4_reified

import kotlin.reflect.typeOf

inline fun <reified T> Any?.castOrNull(): T? = this as? T

inline fun <reified T> List<*>.firstOf(): T? {
    for (item in this) if (item is T) return item
    return null
}

inline fun <reified T> typeName(): String = typeOf<T>().toString()
