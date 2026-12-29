package com.androidaccelerator.p09.ch04

import java.io.IOException
import kotlinx.coroutines.CancellationException

class HttpException(val code: Int) : Exception("HTTP $code")

/** What can go wrong, in the language of the app. Each of them leads to a different screen. */
sealed interface LoadError {
    data object Offline : LoadError
    data object SessionExpired : LoadError
    data class ServerDown(val code: Int) : LoadError
}

sealed interface Outcome<out T> {
    data class Ok<T>(val value: T) : Outcome<T>
    data class Failed(val error: LoadError) : Outcome<Nothing>
}

/** The border: outside, exceptions fly. Inside, there are values. What we don't expect goes on flying, it's a bug. */
suspend fun <T> outcomeOf(block: suspend () -> T): Outcome<T> = try {
    Outcome.Ok(block())
} catch (e: IOException) {
    Outcome.Failed(LoadError.Offline)
} catch (e: HttpException) {
    Outcome.Failed(if (e.code == 401) LoadError.SessionExpired else LoadError.ServerDown(e.code))
}

/** ❌ Catches everything: the cancellation, the typo in our code, and an OutOfMemoryError. */
suspend fun <T> tooKind(block: suspend () -> T): Result<T> = runCatching { block() }

/** If you want to use `Result`, then at least like this. */
suspend fun <T> resultOf(block: suspend () -> T): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) { throw e } catch (e: Exception) { Result.failure(e) }

/** The words belong to the UI. Because of the sealed type, the compiler asks about each new error. */
data class ErrorUi(val text: String, val button: String?)

fun LoadError.toUi(): ErrorUi = when (this) {
    LoadError.Offline -> ErrorUi("You're offline", "Try again")
    LoadError.SessionExpired -> ErrorUi("Please sign in again", "Sign in")
    is LoadError.ServerDown -> ErrorUi("That's our fault. We're working on it", null)
}
