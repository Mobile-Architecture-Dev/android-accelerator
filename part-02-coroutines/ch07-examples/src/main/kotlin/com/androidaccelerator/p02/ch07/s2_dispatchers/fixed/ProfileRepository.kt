package com.androidaccelerator.p02.ch07.s2_dispatchers.fixed

import com.androidaccelerator.p02.ch07.s2_dispatchers.ProfileApi
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ProfileRepository(
    private val api: ProfileApi,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) {
    suspend fun name(): String = withContext(io) { api.name() }
}
