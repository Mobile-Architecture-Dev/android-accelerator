package com.androidaccelerator.p02.ch04.s3_context.buggy

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import java.io.File

/** Throws an IllegalStateException: `emit` comes from another context. */
fun lines(file: File, io: CoroutineDispatcher): Flow<String> = flow {
    withContext(io) {
        file.readLines().forEach { emit(it) }
    }
}
