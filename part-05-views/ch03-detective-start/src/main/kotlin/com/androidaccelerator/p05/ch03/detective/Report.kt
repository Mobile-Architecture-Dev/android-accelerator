package com.androidaccelerator.p05.ch03.detective

enum class Suspect {
    /** Work inside of the frame, on the Main Thread: measure, layout, onDraw(). */
    MAIN_THREAD_IN_THE_FRAME,

    /** Work on the Main Thread that has nothing to do with the frame, and makes it start late. */
    MAIN_THREAD_BEFORE_THE_FRAME,

    /** The Main Thread is done quickly. The RenderThread isn't. */
    RENDER_THREAD,
}

/** Your report. TODO: record a trace for each case with record.sh, and write down who did it. */
object Report {
    val caseA: Suspect? = null
    val caseB: Suspect? = null
    val caseC: Suspect? = null
}
