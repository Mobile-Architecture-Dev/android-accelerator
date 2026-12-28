package com.androidaccelerator.p02.ch02.s7_scopes

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async

/** One per process. Created in the Application class or by the DI framework, and never cancelled. */
fun createAppScope(dispatcher: CoroutineDispatcher, report: (Throwable) -> Unit) = CoroutineScope(
    SupervisorJob() + dispatcher + CoroutineName("app") +
        CoroutineExceptionHandler { _, e -> report(e) },
)

class DraftRepository(
    private val appScope: CoroutineScope,
    private val upload: suspend (String) -> Unit,
) {
    /** The caller can stop waiting. The upload goes on. */
    suspend fun save(draft: String) {
        appScope.async { upload(draft) }.await()
    }
}
