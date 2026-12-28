package com.androidaccelerator.p02.ch08.strangler

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import java.io.IOException
import java.util.concurrent.TimeUnit.SECONDS
import kotlin.test.Test
import kotlin.test.assertEquals

class StranglerTest {
    private class FakeApi(val load: suspend (String) -> User = { User(it, "Mina") }) : UserApi {
        override suspend fun load(id: String) = load.invoke(id)
        override suspend fun rename(id: String, name: String) = User(id, name)
    }

    @Test fun `1 - the new and the old interface give the same user`(): Unit = runBlocking {
        val (new, old) = createRepositories(FakeApi())
        assertEquals(User("7", "Mina"), new.user("7"))
        assertEquals(User("7", "Mina"), old.user("7").timeout(1, SECONDS).blockingGet())
    }

    @Test fun `2 - an old screen sees a change that comes from new code`(): Unit = runBlocking {
        val (new, old) = createRepositories(FakeApi())
        val screen = old.changes().test()
        new.rename("7", "Noor")
        screen.awaitCount(1).assertValue(User("7", "Noor")).dispose()
    }

    @Test fun `3 - a new screen sees a change that comes from old code`(): Unit = runBlocking {
        val (new, old) = createRepositories(FakeApi())
        val change = async(Dispatchers.Unconfined, CoroutineStart.UNDISPATCHED) { new.changes.first() }
        old.rename("7", "Noor").timeout(1, SECONDS).blockingGet()
        assertEquals(User("7", "Noor"), withTimeout(1_000) { change.await() })
    }

    @Test fun `4 - dispose in an old screen cancels the request`(): Unit = runBlocking {
        val started = CompletableDeferred<Unit>(); val cancelled = CompletableDeferred<Unit>()
        val (_, old) = createRepositories(FakeApi {
            started.complete(Unit)
            try { awaitCancellation() } finally { cancelled.complete(Unit) }
        })
        val request = old.user("7").subscribe({ }, { })
        withTimeout(1_000) { started.await() }
        request.dispose()
        withTimeout(1_000) { cancelled.await() }
    }

    @Test fun `5 - an old screen gets the original error`() {
        val (_, old) = createRepositories(FakeApi { delay(10); throw IOException("offline") })
        old.user("7").test().awaitDone(1, SECONDS).assertError { it is IOException && it.message == "offline" }
    }
}
