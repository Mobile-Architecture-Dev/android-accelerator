package com.androidaccelerator.p10.ch04

import java.util.Base64
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable data class Claims(val sub: String, val exp: Long, val iat: Long = 0)

private val json = Json { ignoreUnknownKeys = true }

/** Reads, and does NOT check the signature. Fine for a hint, never for a decision. */
fun peek(jwt: String): Claims =
    json.decodeFromString(Base64.getUrlDecoder().decode(jwt.split(".")[1]).decodeToString()) // 👈 no key needed
