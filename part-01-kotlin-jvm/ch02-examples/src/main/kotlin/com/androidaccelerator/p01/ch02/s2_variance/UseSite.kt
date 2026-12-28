package com.androidaccelerator.p01.ch02.s2_variance

class Box<T>(var content: T)        // reads and writes: invariant

fun move(from: Box<out Animal>, to: Box<in Animal>) {
    to.content = from.content       // read from `out`, write to `in`
}

fun <T> moveAll(from: MutableList<out T>, to: MutableList<T>) {
    while (from.isNotEmpty()) to.add(from.removeAt(0))
}
