@file:JvmName("Strings")

package com.androidaccelerator.p01.ch03.s6_interop

@JvmName("capitalize")
fun String.capitalizeFirst(): String = replaceFirstChar { it.uppercase() }
