package com.androidaccelerator.p03.ch06.coroner

enum class Arrival { FRESH, SAME_PROCESS, BACK_FROM_THE_DEAD }

/** One object per process. Sees each onCreate of an activity. */
class ReturnWatcher {
    private var firstActivity = true

    fun onActivityCreated(hasSavedState: Boolean): Arrival {
        val first = firstActivity
        firstActivity = false
        return when {
            !first -> Arrival.SAME_PROCESS                    // a rotation, or the next screen
            hasSavedState -> Arrival.BACK_FROM_THE_DEAD       // the state is older than the process
            else -> Arrival.FRESH
        }
    }
}
