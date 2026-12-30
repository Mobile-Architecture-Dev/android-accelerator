package com.androidaccelerator.p14.ch04.balloons

/** One object in a heap dump. [refs] are its fields: name of the field, and id of the other object. */
data class Obj(val id: Int, val type: String, val bytes: Int, val refs: List<Ref> = emptyList())

data class Ref(val field: String, val to: Int, val weak: Boolean = false)

/** [roots] are the hands that hold everything: threads, static fields, native code. */
data class Heap(val objects: Map<Int, Obj>, val roots: Map<Int, String>)

/** From the root to the leaked object, such as `["static PriceTicker", "listeners", "[0]", "this$0"]`. */
data class LeakPath(val steps: List<String>)

data class Leak(val signature: String, val count: Int, val retainedBytes: Int, val example: LeakPath)

interface Detective {
    /** The shortest way from a root. Null: nobody holds it, the garbage collector will get it. */
    fun pathTo(heap: Heap, id: Int): LeakPath?

    /** How much would be free if this object was gone? With everything that only it holds. */
    fun retainedBytes(heap: Heap, id: Int): Int

    /** [watched] should have been gone long ago. The same bug is one leak, the most expensive one first. */
    fun report(heap: Heap, watched: List<Int>): List<Leak>
}
