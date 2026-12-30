package com.androidaccelerator.p10.ch04

import java.util.Base64
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TestTimeSource
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import mockwebserver3.Dispatcher
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.RecordedRequest
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response

class AuthTest {
    /** The example from RFC 7636, appendix B. */
    @Test fun `our challenge is the one from the standard`() =
        assertEquals("E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM", challengeOf("dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk"))

    @Test fun `a verifier has 43 characters and is never the same`() { assertEquals(43, newVerifier().length); assertFalse(newVerifier() == newVerifier()) }

    @Test fun `everybody can read a JWT`() {
        fun part(s: String) = Base64.getUrlEncoder().withoutPadding().encodeToString(s.encodeToByteArray())
        val jwt = "${part("""{"alg":"RS256"}""")}.${part("""{"sub":"ada","exp":1800000000,"role":"admin"}""")}.no-signature-at-all"
        assertEquals("ada", peek(jwt).sub) // a forged token, and we didn't notice
    }

    @Test fun `expiry with a margin, on a monotonic clock`() {
        val clock = TestTimeSource(); val expiry = Expiry(15.minutes, clock)
        clock += 14.minutes - 1.seconds; assertFalse(expiry.isDue()); clock += 1.seconds; assertTrue(expiry.isDue())
    }

    @Test fun `fifty failures, one logout, and the draft survives`() = runTest {
        val drafts = DraftVault().apply { write("mail-1", "Dear") }; val wiped = AtomicInteger()
        val logout = ForcedLogout(listOf(PersonalData { error("disk full") }, PersonalData { wiped.incrementAndGet() }), drafts)
        List(50) { launch { logout.end("ada", "mail/1") } }.forEach { it.join() }
        assertEquals(1, wiped.get()); assertEquals(SessionEnded("ada", "mail/1"), logout.sessionEnded.first())
        assertEquals(emptyMap(), drafts.restore("bob")); assertEquals("Dear", drafts.restore("ada")["mail-1"])
    }

    private fun finishedWithin2Seconds(calls: Int): Int = MockWebServer().use { server ->
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest) = when {
                request.target == "/refresh" -> MockResponse(body = "new")
                request.headers["Authorization"] == "Bearer new" -> MockResponse(body = "ok")
                else -> MockResponse.Builder().code(401).headersDelay(200, TimeUnit.MILLISECONDS).build()
            }
        }
        server.start()
        lateinit var client: OkHttpClient
        client = OkHttpClient.Builder().authenticator(QueueingAuthenticator(server.url("/refresh")) { client }).build()
        val done = CountDownLatch(calls); val ok = AtomicInteger()
        repeat(calls) {
            client.newCall(Request(server.url("/$it"))).enqueue(object : Callback {
                override fun onFailure(call: Call, e: java.io.IOException) = done.countDown()
                override fun onResponse(call: Call, response: Response) { response.close(); ok.incrementAndGet(); done.countDown() }
            })
        }
        done.await(2, TimeUnit.SECONDS); client.dispatcher.executorService.shutdownNow(); ok.get()
    }

    @Test fun `four calls get through`() = assertEquals(4, finishedWithin2Seconds(4))
    @Test fun `five stand still for ever`() = assertEquals(0, finishedWithin2Seconds(5))
}
