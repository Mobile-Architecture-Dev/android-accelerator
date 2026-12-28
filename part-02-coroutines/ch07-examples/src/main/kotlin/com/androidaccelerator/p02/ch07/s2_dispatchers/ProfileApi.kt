package com.androidaccelerator.p02.ch07.s2_dispatchers

fun interface ProfileApi {
    suspend fun name(): String
}
