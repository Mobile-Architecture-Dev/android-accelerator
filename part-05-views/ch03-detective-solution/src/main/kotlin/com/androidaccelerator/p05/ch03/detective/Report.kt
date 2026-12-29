package com.androidaccelerator.p05.ch03.detective

enum class Suspect {
    /** Work inside of the frame, on the Main Thread: measure, layout, onDraw(). */
    MAIN_THREAD_IN_THE_FRAME,

    /** Work on the Main Thread that has nothing to do with the frame, and makes it start late. */
    MAIN_THREAD_BEFORE_THE_FRAME,

    /** The Main Thread is done quickly. The RenderThread isn't. */
    RENDER_THREAD,
}

/** Your report. Taken from the traces that record.sh has recorded. */
object Report {
    val caseA: Suspect? = Suspect.MAIN_THREAD_IN_THE_FRAME
    val caseB: Suspect? = Suspect.RENDER_THREAD
    val caseC: Suspect? = Suspect.MAIN_THREAD_BEFORE_THE_FRAME
}
