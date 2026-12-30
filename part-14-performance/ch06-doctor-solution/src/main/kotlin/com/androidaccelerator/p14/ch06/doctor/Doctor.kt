package com.androidaccelerator.p14.ch06.doctor

/** How the app starts today. Each step gives up more, and is more likely to work. */
enum class StartMode { NORMAL, WITHOUT_EXPERIMENTS, WITHOUT_CACHE, SAFE_MODE }

/** Survives the end of the process. In the app, a tiny file. */
interface Notebook { var text: String }

interface Doctor {
    /** The first line of the app. Decides how to start, and writes down that a start has begun. */
    fun starting(nowMs: Long): StartMode

    /** The app has been running well for a while. Everything's forgiven. */
    fun healthy()

    /** From the crash handler. */
    fun crashed(nowMs: Long)
}

data class Frame(val type: String, val method: String, val line: Int)
data class Crash(val exception: String, val message: String, val frames: List<Frame>, val cause: Crash? = null)

interface Sorter {
    /** The same bug always gets the same name. Two bugs never do. */
    fun groupOf(crash: Crash): String
}
