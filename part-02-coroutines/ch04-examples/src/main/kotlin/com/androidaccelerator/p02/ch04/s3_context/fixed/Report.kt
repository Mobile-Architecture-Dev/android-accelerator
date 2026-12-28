package com.androidaccelerator.p02.ch04.s3_context.fixed

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.io.File

/** Everything above `flowOn` runs on [io]. The collector stays where it is. */
fun lines(file: File, io: CoroutineDispatcher): Flow<String> = flow {
    file.readLines().forEach { emit(it) }
}.flowOn(io)
