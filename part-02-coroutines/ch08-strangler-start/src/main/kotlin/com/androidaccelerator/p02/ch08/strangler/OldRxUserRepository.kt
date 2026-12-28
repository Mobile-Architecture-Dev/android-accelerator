package com.androidaccelerator.p02.ch08.strangler

import io.reactivex.rxjava3.core.Observable
import io.reactivex.rxjava3.core.Single
import io.reactivex.rxjava3.subjects.PublishSubject
import kotlinx.coroutines.runBlocking

/** The old world: its own subject, and a thread that's blocked during each request. */
class OldRxUserRepository(private val api: UserApi) : RxUserRepository {
    private val subject = PublishSubject.create<User>()

    override fun user(id: String): Single<User> = Single.fromCallable { runBlocking { api.load(id) } }
    override fun rename(id: String, name: String): Single<User> =
        Single.fromCallable { runBlocking { api.rename(id, name) } }.doOnSuccess(subject::onNext)
    override fun changes(): Observable<User> = subject
}

// TODO: 1. a new class with the logic, which implements UserRepository
// TODO: 2. a thin adapter around it, which implements RxUserRepository
fun createRepositories(api: UserApi): Pair<UserRepository, RxUserRepository> = TODO("return both, on top of the same source")
