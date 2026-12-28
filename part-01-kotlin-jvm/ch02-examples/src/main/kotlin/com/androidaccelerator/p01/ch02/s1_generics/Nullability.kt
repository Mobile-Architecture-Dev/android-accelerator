package com.androidaccelerator.p01.ch02.s1_generics

fun <T> describeLoose(value: T): String = "length ${value.toString().length}"   // T can be null

fun <T : Any> describeStrict(value: T): String = "length ${value.toString().length}"

fun <T> T.orElse(fallback: T & Any): T & Any = this ?: fallback
