package com.androidaccelerator.p01.ch02.s3_erasure

import java.lang.reflect.ParameterizedType
import java.lang.reflect.Type

abstract class TypeRef<T> {
    val type: Type = (javaClass.genericSuperclass as ParameterizedType).actualTypeArguments[0]
}

fun main() {
    val ref = object : TypeRef<List<String>>() {}   // 👈 a subclass writes the type down
    println(ref.type)
}
