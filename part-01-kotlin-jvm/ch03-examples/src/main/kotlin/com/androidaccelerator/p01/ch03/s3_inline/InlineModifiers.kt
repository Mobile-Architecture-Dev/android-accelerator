package com.androidaccelerator.p01.ch03.s3_inline

class TaskQueue {
    private val tasks = mutableListOf<Runnable>()
    fun post(task: Runnable) { tasks += task }
    fun runAll() { tasks.forEach { it.run() }; tasks.clear() }
}

inline fun TaskQueue.postSafely(
    crossinline work: () -> Unit,           // 👈 called later, from inside a Runnable
    noinline onError: (Exception) -> Unit,  // 👈 stored as an object
) {
    val report: (Exception) -> Unit = onError
    post { try { work() } catch (e: Exception) { report(e) } }
}
