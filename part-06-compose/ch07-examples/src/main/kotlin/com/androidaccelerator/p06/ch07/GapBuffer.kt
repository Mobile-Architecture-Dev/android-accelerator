package com.androidaccelerator.p06.ch07

/** A filing cabinet with a moving empty drawer. The real one stores groups and slots like this. */
class GapBuffer(capacity: Int) {
    private val slots = arrayOfNulls<Any>(capacity)
    private var gapStart = 0
    private var gapEnd = capacity
    var moved = 0                              // how many elements have been carried around
        private set

    val size get() = slots.size - (gapEnd - gapStart)

    fun insert(index: Int, value: Any) {
        check(gapStart < gapEnd) { "full: the real one would grow now" }
        moveGapTo(index)
        slots[gapStart++] = value
    }

    fun removeAt(index: Int) {
        moveGapTo(index)
        slots[gapEnd++] = null                 // the gap swallows it
    }

    private fun moveGapTo(index: Int) {
        while (gapStart > index) { slots[--gapEnd] = slots[--gapStart]; slots[gapStart] = null; moved++ }
        while (gapStart < index) { slots[gapStart++] = slots[gapEnd]; slots[gapEnd++] = null; moved++ }
    }

    fun toList(): List<Any?> = slots.take(gapStart) + slots.drop(gapEnd)
    fun picture() = slots.joinToString("") { it?.toString() ?: "_" }
}
