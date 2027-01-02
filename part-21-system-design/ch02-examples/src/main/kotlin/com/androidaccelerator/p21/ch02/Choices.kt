package com.androidaccelerator.p21.ch02

enum class Transport { PUSH, POLLING, SSE, WEBSOCKET }

data class News(val screenVisible: Boolean, val bothWays: Boolean, val maxDelaySeconds: Int)

/** The order of the questions matters: the first one rules out the most. */
fun transportFor(news: News): Transport = when {
    !news.screenVisible -> Transport.PUSH
    news.bothWays -> Transport.WEBSOCKET
    news.maxDelaySeconds >= 60 -> Transport.POLLING
    else -> Transport.SSE
}

enum class Worker { COROUTINE, WORK_MANAGER, TRANSFER_JOB, FOREGROUND_SERVICE }

data class Work(
    val mustSurviveTheScreen: Boolean,
    val userWatchesAllTheTime: Boolean = false,
    val largeTransferTheUserStarted: Boolean = false,
)

fun workerFor(work: Work): Worker = when {
    !work.mustSurviveTheScreen -> Worker.COROUTINE
    work.largeTransferTheUserStarted -> Worker.TRANSFER_JOB
    work.userWatchesAllTheTime -> Worker.FOREGROUND_SERVICE
    else -> Worker.WORK_MANAGER
}
