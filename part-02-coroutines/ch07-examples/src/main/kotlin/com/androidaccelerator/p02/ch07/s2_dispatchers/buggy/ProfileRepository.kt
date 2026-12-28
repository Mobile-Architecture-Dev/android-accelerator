package com.androidaccelerator.p02.ch07.s2_dispatchers.buggy

import com.androidaccelerator.p02.ch07.s2_dispatchers.ProfileApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** The test can't replace the dispatcher: real threads, real time. */
class ProfileRepository(private val api: ProfileApi) {
    suspend fun name(): String = withContext(Dispatchers.IO) { api.name() }
}
