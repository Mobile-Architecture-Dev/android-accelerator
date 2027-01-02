package com.androidaccelerator.p21.ch13

/** What the server can tell every SDK that was ever shipped. Design this first, as you can't add it later. */
sealed interface ServerSays {
    data object Thanks : ServerSays
    data class Later(val seconds: Long) : ServerSays
    data object TooLarge : ServerSays
    data object NeverAgain : ServerSays
}

fun read(status: Int, retryAfter: Long?): ServerSays = when (status) {
    in 200..299 -> ServerSays.Thanks
    410 -> ServerSays.NeverAgain
    413 -> ServerSays.TooLarge
    429, in 500..599 -> ServerSays.Later(retryAfter ?: 60)
    else -> ServerSays.Thanks // our mistake: the packet is broken, and it stays broken. Throw it away, and count it.
}
