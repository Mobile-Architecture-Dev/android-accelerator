package com.androidaccelerator.p11.ch01

enum class Tool {
    COROUTINE, WORK_MANAGER, EXPEDITED_WORK, TRANSFER_JOB, FOREGROUND_SERVICE,
    EXACT_ALARM, INEXACT_ALARM, PUSH_MESSAGE,
}

/** The questions to ask about a piece of work before you pick an API. */
data class Need(
    /** The result only matters while the user looks at this screen. */
    val onlyWhileVisible: Boolean = false,
    /** The news starts on a server, not on the phone. */
    val serverKnowsFirst: Boolean = false,
    /** The user expects it at one exact minute, like an alarm clock. */
    val atExactMinute: Boolean = false,
    /** It is only a nudge at about some time. */
    val atAboutTime: Boolean = false,
    /** The user pressed a button and waits for a long upload or download. */
    val userStartedTransfer: Boolean = false,
    /** The user notices it all the time: music, navigation, a call, a run being tracked. */
    val userNoticesItNonStop: Boolean = false,
    /** Short, and it should start now. */
    val shortAndUrgent: Boolean = false,
)

/** Reads from top to bottom. The first yes wins. */
fun chooseTool(need: Need): Tool = when {
    need.onlyWhileVisible -> Tool.COROUTINE
    need.serverKnowsFirst -> Tool.PUSH_MESSAGE
    need.atExactMinute -> Tool.EXACT_ALARM
    need.atAboutTime -> Tool.INEXACT_ALARM
    need.userNoticesItNonStop -> Tool.FOREGROUND_SERVICE
    need.userStartedTransfer -> Tool.TRANSFER_JOB
    need.shortAndUrgent -> Tool.EXPEDITED_WORK
    else -> Tool.WORK_MANAGER
}
