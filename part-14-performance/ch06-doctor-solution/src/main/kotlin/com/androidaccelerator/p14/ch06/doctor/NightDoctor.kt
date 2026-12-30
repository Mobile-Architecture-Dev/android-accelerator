package com.androidaccelerator.p14.ch06.doctor

/**
 * Counts starts that ended badly within [earlyMs]. A crash after an hour is a bug, but no loop.
 * A start that never reported back (native crash, killed) counts, too.
 */
class NightDoctor(private val notebook: Notebook, private val earlyMs: Long = 10_000) : Doctor {
    private data class Note(val bad: Int, val startedAt: Long?)

    private fun read(): Note = runCatching {
        val (bad, startedAt) = notebook.text.split(';')
        Note(bad.toInt().coerceAtLeast(0), startedAt.toLongOrNull())
    }.getOrDefault(Note(0, null)) // an empty or broken notebook must never be the reason for a crash

    private fun write(note: Note) { notebook.text = "${note.bad};${note.startedAt ?: ""}" }

    override fun starting(nowMs: Long): StartMode {
        val last = read()
        val bad = if (last.startedAt != null) last.bad + 1 else last.bad
        write(Note(bad, nowMs))
        return when {
            bad < 2 -> StartMode.NORMAL
            bad < 3 -> StartMode.WITHOUT_EXPERIMENTS
            bad < 4 -> StartMode.WITHOUT_CACHE
            else -> StartMode.SAFE_MODE
        }
    }

    override fun healthy() = write(Note(0, null))

    override fun crashed(nowMs: Long) {
        val note = read()
        val startedAt = note.startedAt ?: return // was healthy already
        val early = nowMs - startedAt in 0..earlyMs
        write(if (early) Note(note.bad + 1, null) else Note(0, null))
    }
}
