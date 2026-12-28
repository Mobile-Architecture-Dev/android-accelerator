package com.androidaccelerator.p03.ch06.coroner

enum class Arrival { FRESH, SAME_PROCESS, BACK_FROM_THE_DEAD }

/** One object per process. Sees each onCreate of an activity. */
class ReturnWatcher {
    fun onActivityCreated(hasSavedState: Boolean): Arrival = TODO("Step 3: how can you tell a rotation from a new process?")
}
