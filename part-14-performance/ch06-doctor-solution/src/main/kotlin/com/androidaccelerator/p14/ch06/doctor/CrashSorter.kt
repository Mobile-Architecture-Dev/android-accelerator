package com.androidaccelerator.p14.ch06.doctor

class CrashSorter(private val ours: String) : Sorter {
    override fun groupOf(crash: Crash): String {
        val root = generateSequence(crash) { it.cause }.last()
        val frames = root.frames.filter { it.type.startsWith(ours) }.ifEmpty { root.frames }
        // Without the message and without line numbers: both change, and the bug is still the same.
        return (listOf(root.exception) + frames.take(2).map { "${withoutNumbers(it.type)}.${withoutNumbers(it.method)}" }).joinToString(" | ")
    }

    /** `Checkout$pay$1` and `Checkout$pay$2` are the same lambda, before and after a small change. */
    private fun withoutNumbers(name: String) = name.replace(Regex("[$]\\d+"), "")
}
