package com.androidaccelerator.p18.ch05.diary

private const val MAX_DIFFERENT = 20

class MyDiary(private val home: String, private val version: String, private val next: Handler) : Diary {
    private var allowed = false
    private val counts = LinkedHashMap<Entry, Int>()

    override fun onCrash(crash: Crash) {
        try {
            if (allowed && isOurs(crash)) write(crash)
        } catch (_: Exception) {
            // Our diary isn't worth a second crash.
        } finally {
            next.handle(crash)
        }
    }

    /** Ours is the one that was thrown in our code. Code of Java and Kotlin at the top belongs to whoever called it. */
    private fun isOurs(crash: Crash) =
        crash.frames.firstOrNull { frame -> LIBRARIES.none { frame.className.startsWith(it) } }?.let(::isAtHome) == true

    private fun isAtHome(frame: Frame) = frame.className.startsWith("$home.")

    private fun write(crash: Crash) {
        val entry = Entry(crash.type, crash.frames.filter(::isAtHome).map { it.className }, version, count = 0)
        if (entry in counts || counts.size < MAX_DIFFERENT) counts.merge(entry, 1, Int::plus)
    }

    override fun consent(given: Boolean) {
        allowed = given
        if (!given) counts.clear()
    }

    override fun takeEntries(max: Int): List<Entry> {
        val result = counts.entries.sortedByDescending { it.value }.take(max).map { (entry, count) -> entry.copy(count = count) }
        counts.clear()
        return result
    }

    private companion object { val LIBRARIES = listOf("java.", "javax.", "kotlin.", "kotlinx.", "android.") }
}
