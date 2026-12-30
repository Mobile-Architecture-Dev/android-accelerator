package com.androidaccelerator.p13.ch02

import app.cash.turbine.test
import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.AfterEachCallback
import org.junit.jupiter.api.extension.BeforeEachCallback
import org.junit.jupiter.api.extension.ExtensionContext
import org.junit.jupiter.api.extension.RegisterExtension

/** The MainDispatcherRule from chapter 2.7, for JUnit 5 and 6. */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherExtension(private val dispatcher: TestDispatcher = StandardTestDispatcher()) :
    BeforeEachCallback, AfterEachCallback {
    override fun beforeEach(context: ExtensionContext) = Dispatchers.setMain(dispatcher)
    override fun afterEach(context: ExtensionContext) = Dispatchers.resetMain()
}

class FakeWeather : Weather {
    val rain = mutableMapOf<String, Int>()
    val reports = mutableListOf<String>()

    /** If it's set, the answer only comes when the test says so. */
    var gate: CompletableDeferred<Unit>? = null

    override suspend fun chanceOfRain(city: String): Int {
        gate?.await()
        return rain[city] ?: throw IOException("Unknown city $city")
    }

    override fun report(text: String) { reports += text }
}

@OptIn(ExperimentalCoroutinesApi::class)
class UmbrellaViewModelTest {
    @JvmField @RegisterExtension val main = MainDispatcherExtension()

    private val weather = FakeWeather().apply { rain += mapOf("Oslo" to 80, "Cairo" to 1) }
    private val model = UmbrellaViewModel(weather)

    @Test fun `the end is all that counts`() = runTest {
        model.ask("Cairo")
        advanceUntilIdle()
        assertEquals(UmbrellaState.Answer(takeUmbrella = false), model.state.value)
    }

    @Test fun `the way there counts, too`() = runTest {
        model.state.test {
            assertEquals(UmbrellaState.Looking, awaitItem())
            model.ask("Oslo")
            assertEquals(UmbrellaState.Answer(takeUmbrella = true), awaitItem())
            model.ask("Atlantis")
            assertEquals(UmbrellaState.Looking, awaitItem())
            assertEquals(UmbrellaState.NoIdea, awaitItem())
        }
    }

    @Test fun `with a gate, the test decides when the answer comes`() = runTest {
        weather.gate = CompletableDeferred()
        model.state.test {
            assertEquals(UmbrellaState.Looking, awaitItem())
            model.ask("Oslo")
            advanceUntilIdle()
            expectNoEvents() // still looking
            weather.gate?.complete(Unit)
            assertEquals(UmbrellaState.Answer(takeUmbrella = true), awaitItem())
        }
    }
}
