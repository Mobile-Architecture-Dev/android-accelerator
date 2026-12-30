package com.androidaccelerator.p10.ch04.refresh

data class Tokens(val access: String, val refresh: String)

/** Encrypted on disk in a real app (→ 15.2), in memory here. Has to be thread-safe. */
interface TokenStore {
    fun read(): Tokens?
    fun write(tokens: Tokens?)
}

/** The refresh token isn't valid any more. The person has to sign in again. */
class SessionExpired : Exception()

/** The endpoint for new tokens. Throws [SessionExpired], or an IOException if there's no network. */
fun interface AuthServer {
    suspend fun refresh(refreshToken: String): Tokens
}
