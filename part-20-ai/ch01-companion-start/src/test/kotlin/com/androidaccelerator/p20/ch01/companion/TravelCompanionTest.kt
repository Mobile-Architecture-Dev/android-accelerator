package com.androidaccelerator.p20.ch01.companion

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private class FakeModel(val ready: Boolean = true, val say: suspend (call: Int, out: suspend (String) -> Unit) -> Unit) : TextModel {
    val asked = mutableListOf<String>()
    override suspend fun isReady() = ready
    override fun answer(text: String): Flow<String> = flow {
        asked += text
        say(asked.size) { emit(it) }
    }
}

private fun says(vararg pieces: String) = FakeModel { _, out -> pieces.forEach { out(it) } }

@OptIn(ExperimentalCoroutinesApi::class)
class TravelCompanionTest {
    private val diary = Diary("Rain in Porto. Then the best soup of my life. Slept well.", isPrivate = false)
    private val missing = FakeModel(ready = false) { _, _ -> error("Nobody is here.") }

    private suspend fun last(phone: TextModel, cloud: TextModel, text: Diary = diary) =
        TravelCompanion(phone, cloud).summarize(text).toList().last()

    @Test fun the_phone_goes_first_and_the_cloud_hears_nothing() = runTest {
        val cloud = says("cloud")
        assertEquals(Summary("Rain, soup.", Source.PHONE, done = true), last(says("Rain, ", "soup."), cloud))
        assertEquals(emptyList(), cloud.asked)
    }

    @Test fun an_older_phone_uses_the_cloud() = runTest {
        assertEquals(Summary("From above.", Source.CLOUD, done = true), last(missing, says("From ", "above.")))
        assertEquals(emptyList(), missing.asked)
    }

    @Test fun a_private_diary_never_leaves_the_phone() = runTest {
        val cloud = says("cloud")
        val answer = last(missing, cloud, diary.copy(isPrivate = true))
        assertEquals(Summary("Rain in Porto.", Source.NO_AI, done = true), answer)
        assertEquals(emptyList(), cloud.asked)
    }

    @Test fun a_long_diary_does_not_fit_into_the_phone() = runTest {
        val phone = says("phone")
        assertEquals(Source.CLOUD, last(phone, says("cloud"), Diary("x".repeat(12_001), isPrivate = false)).from)
        assertEquals(emptyList(), phone.asked)
    }

    @Test fun a_busy_phone_gets_a_second_chance_but_no_third() = runTest {
        val once = FakeModel { call, out -> if (call == 1) throw Busy(1.seconds) else out("Rain.") }
        assertEquals(Source.PHONE, last(once, says("cloud")).from)
        assertEquals(1_000, currentTime)
        val always = FakeModel { _, _ -> throw Busy(1.seconds) }
        assertEquals(Source.CLOUD, last(always, says("cloud")).from)
        assertEquals(2, always.asked.size)
        val fullyBooked = FakeModel { _, _ -> throw Busy(5.minutes) }
        assertEquals(Source.CLOUD, last(fullyBooked, says("cloud")).from)
        assertTrue(currentTime < 10_000, "Nobody waits for five minutes.")
    }

    @Test fun an_empty_battery_budget_is_not_asked_again() = runTest {
        val phone = FakeModel { _, _ -> throw Exhausted() }
        assertEquals(Source.CLOUD, last(phone, says("cloud")).from)
        assertEquals(1, phone.asked.size)
    }

    @Test fun silence_is_an_answer_too() = runTest {
        val silent = FakeModel { _, _ -> awaitCancellation() }
        assertEquals(Source.CLOUD, last(silent, says("cloud")).from)
        assertEquals(3_000, currentTime)
        val slowButAlive = FakeModel { _, out -> repeat(5) { delay(2_000); out("a") } }
        assertEquals(Summary("aaaaa", Source.PHONE, done = true), last(slowButAlive, says("cloud")))
    }

    @Test fun two_models_never_mix_in_one_text() = runTest {
        val breaks = FakeModel { _, out -> out("Rain and "); delay(100); error("The model crashed.") }
        val all = TravelCompanion(breaks, says("Soup ", "in Porto.")).summarize(diary).toList()
        assertEquals(listOf("Rain and ", "Soup ", "Soup in Porto.", "Soup in Porto."), all.map { it.text })
        assertEquals(listOf(false, false, false, true), all.map { it.done })
    }

    @Test fun whoever_leaves_pays_nothing() = runTest {
        val phone = FakeModel { _, out -> out("Rain"); delay(1_000); out(" and soup") }
        val cloud = says("cloud")
        val screen = launch { TravelCompanion(phone, cloud).summarize(diary).collect { } }
        delay(500)
        screen.cancel()
        screen.join()
        assertEquals(listOf(1, 0), listOf(phone.asked.size, cloud.asked.size))
        assertFailsWith<IllegalStateException> {
            TravelCompanion(says("Rain"), cloud).summarize(diary).collect { error("The screen broke.") }
        }
        assertEquals(0, cloud.asked.size)
    }
}
