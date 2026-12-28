package com.androidaccelerator.p02.ch08.strangler

import io.reactivex.rxjava3.core.Observable
import io.reactivex.rxjava3.core.Single
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.rx3.asObservable
import kotlinx.coroutines.rx3.rxSingle

/** The logic lives here, and only here. */
class CoroutineUserRepository(private val api: UserApi) : UserRepository {
    private val _changes = MutableSharedFlow<User>(extraBufferCapacity = 64)
    override val changes: Flow<User> = _changes.asSharedFlow()

    override suspend fun user(id: String): User = api.load(id)
    override suspend fun rename(id: String, name: String): User =
        api.rename(id, name).also { _changes.emit(it) }
}

/** No logic, only translation. Delete it together with the last Rx screen. */
@Deprecated("Use UserRepository", ReplaceWith("UserRepository"))
class RxUserRepositoryAdapter(private val repository: UserRepository) : RxUserRepository {
    override fun user(id: String): Single<User> = rxSingle { repository.user(id) }
    override fun rename(id: String, name: String): Single<User> = rxSingle { repository.rename(id, name) }
    override fun changes(): Observable<User> = repository.changes.asObservable()
}

@Suppress("DEPRECATION")
fun createRepositories(api: UserApi): Pair<UserRepository, RxUserRepository> {
    val repository = CoroutineUserRepository(api)
    return repository to RxUserRepositoryAdapter(repository)
}
