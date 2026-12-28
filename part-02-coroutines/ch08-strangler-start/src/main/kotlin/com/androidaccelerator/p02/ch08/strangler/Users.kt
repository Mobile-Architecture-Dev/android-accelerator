package com.androidaccelerator.p02.ch08.strangler

import io.reactivex.rxjava3.core.Observable
import io.reactivex.rxjava3.core.Single
import kotlinx.coroutines.flow.Flow

data class User(val id: String, val name: String)

/** The network. It already speaks coroutines. */
interface UserApi {
    suspend fun load(id: String): User
    suspend fun rename(id: String, name: String): User
}

/** 40 screens use this interface, some of them in Java. It has to stay for now. */
interface RxUserRepository {
    fun user(id: String): Single<User>
    fun rename(id: String, name: String): Single<User>
    fun changes(): Observable<User>
}

/** The new interface, for all new code. */
interface UserRepository {
    val changes: Flow<User>
    suspend fun user(id: String): User
    suspend fun rename(id: String, name: String): User
}
