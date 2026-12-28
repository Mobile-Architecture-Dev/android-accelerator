package com.androidaccelerator.p02.ch03.mini

import kotlin.coroutines.Continuation
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class MiniCoroutineTest {
    private val loop = EventLoop()
    private val log = mutableListOf<String>()

    @Test fun `1 - go() puts the coroutine into the queue`() {
        loop.go { log += "coroutine" }
        log += "caller"
        loop.run()
        assertEquals(listOf("caller", "coroutine"), log)
    }

    @Test fun `2 - sleep() lets the others work`() {
        loop.go { log += "A1"; loop.sleep(100); log += "A2 at ${loop.now}" }
        loop.go { log += "B1"; loop.sleep(50); log += "B2 at ${loop.now}" }
        loop.run()
        assertEquals(listOf("A1", "B1", "B2 at 50", "A2 at 100"), log)
    }

    @Test fun `3 - await() returns the result, early and late`() {
        val price = loop.go { loop.sleep(100); 42 }
        loop.go { log += "early: ${price.await()} at ${loop.now}" }
        loop.go { loop.sleep(500); log += "late: ${price.await()} at ${loop.now}" }
        loop.run()
        assertEquals(listOf("early: 42 at 100", "late: 42 at 500"), log)
    }

    @Test fun `4 - an exception comes out of await()`() {
        val broken = loop.go<Int> { loop.sleep(10); error("boom") }
        loop.go { assertFailsWith<IllegalStateException> { broken.await() }; log += "caught" }
        loop.run()
        assertEquals(listOf("caught"), log)
    }

    @Test fun `5 - a coroutine always continues in its own turn`() {
        lateinit var callback: Continuation<String>
        loop.go {
            val text: String = suspendCoroutine { callback = it }
            log += text
        }
        loop.post(10) {
            log += "before"
            callback.resume("resumed")
            log += "after"
        }
        loop.run()
        assertEquals(listOf("before", "after", "resumed"), log)
    }
}
