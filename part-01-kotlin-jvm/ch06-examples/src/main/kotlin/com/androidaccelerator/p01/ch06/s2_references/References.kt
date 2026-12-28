package com.androidaccelerator.p01.ch06.s2_references

import java.lang.ref.PhantomReference
import java.lang.ref.ReferenceQueue
import java.lang.ref.SoftReference
import java.lang.ref.WeakReference

class Screen(val name: String) {
    val views = ByteArray(1_000_000)
}

class References(screen: Screen) {
    val queue = ReferenceQueue<Screen>()
    val soft = SoftReference(screen)
    val weak = WeakReference(screen, queue)
    val phantom = PhantomReference(screen, queue)
}

/** Run with a tiny heap (-Xmx32m): what survives when memory is nearly gone? */
fun main() {
    val photo = SoftReference(ByteArray(8_000_000))
    System.gc()
    println("after a normal GC: ${if (photo.get() == null) "cleared" else "still there"}")
    val hoard = mutableListOf<ByteArray>()
    try {
        while (true) hoard += ByteArray(1_000_000)
    } catch (e: OutOfMemoryError) {
        hoard.clear()
        println("after an OutOfMemoryError: ${if (photo.get() == null) "cleared" else "still there"}")
    }
}
