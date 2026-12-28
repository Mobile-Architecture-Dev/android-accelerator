package com.androidaccelerator.p02.ch02.escape

import com.androidaccelerator.p02.ch02.escape.Prediction.CRASH
import com.androidaccelerator.p02.ch02.escape.Prediction.NO_CRASH

val predictions: Map<Int, Prediction> = mapOf(
    1 to CRASH,  // the `try` was over before the coroutine failed
    2 to NO_CRASH,  // the `try` is inside
    3 to NO_CRASH,  // a root `async` keeps the exception until somebody calls `await()`
    4 to CRASH,  // `await()` throws, but the child has already told its parent
    5 to NO_CRASH,  // `coroutineScope` rethrows to its caller
    6 to CRASH,  // a supervisor doesn't handle the exception, it only protects the sibling
    7 to CRASH,  // a child never asks its own handler
    8 to NO_CRASH,  // the root asks its handler
    9 to NO_CRASH,  // a timeout is a `CancellationException`, so nobody reports it
    10 to NO_CRASH,  // under a supervisor, the exception waits for `await()`
)
