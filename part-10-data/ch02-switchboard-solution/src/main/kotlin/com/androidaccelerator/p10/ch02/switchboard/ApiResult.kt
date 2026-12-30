package com.androidaccelerator.p10.ch02.switchboard

import java.io.IOException

/** What can come out of a call. Nobody has to know an exception by heart any more. */
sealed interface ApiResult<out T> {
    data class Ok<T>(val value: T) : ApiResult<T>
    data class HttpError(val code: Int, val body: String) : ApiResult<Nothing>
    data class NoConnection(val cause: IOException) : ApiResult<Nothing>
    data class Unreadable(val cause: Throwable) : ApiResult<Nothing>
}
