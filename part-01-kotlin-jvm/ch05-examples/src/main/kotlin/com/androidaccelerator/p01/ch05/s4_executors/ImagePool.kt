package com.androidaccelerator.p01.ch05.s4_executors

import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.RejectedExecutionHandler
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

fun imagePool(
    core: Int,
    max: Int,
    queueSize: Int,
    onRejected: RejectedExecutionHandler = ThreadPoolExecutor.AbortPolicy(),
): ThreadPoolExecutor {
    val number = AtomicInteger()
    return ThreadPoolExecutor(
        core, max,
        30, TimeUnit.SECONDS,                           // idle extra threads leave after 30 s
        ArrayBlockingQueue(queueSize),                  // 👈 bounded
        { task -> Thread(task, "image-${number.incrementAndGet()}") },
        onRejected,
    )
}
