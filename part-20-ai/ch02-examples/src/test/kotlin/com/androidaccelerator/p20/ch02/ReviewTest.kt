package com.androidaccelerator.p20.ch02

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import java.time.Instant
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals

class ReviewTest {
    private val kolkata = ZoneId.of("Asia/Kolkata")
    private fun at(text: String) = Instant.parse(text)

    /** The test that came with the draft. It has the same blind spot as the code. */
    @Test fun the_test_from_the_same_author_passes() {
        val visits = listOf(at("2027-03-01T12:00:00Z"), at("2027-03-02T12:00:00Z"), at("2027-03-03T12:00:00Z"))
        assertEquals(3, streakDraft(visits, now = at("2027-03-03T18:00:00Z")))
    }

    @Test fun one_question_from_the_review_finds_two_bugs() {
        // In Kolkata: March 1 at 8 a.m., March 2 at 8 a.m., March 3 at 1 a.m.
        val visits = listOf(at("2027-03-01T02:30:00Z"), at("2027-03-02T02:30:00Z"), at("2027-03-02T19:30:00Z"))
        val now = at("2027-03-03T03:30:00Z") // March 3, 9 a.m.
        assertEquals(0, streakDraft(visits, now))
        assertEquals(3, streak(visits, now, kolkata))
        val nextMorning = at("2027-03-04T02:30:00Z") // not opened yet today: nothing is lost
        assertEquals(3, streak(visits, nextMorning, kolkata))
    }

    @Test fun a_cache_that_loads_twice() = runTest {
        suspend fun loads(get: (suspend () -> String) -> suspend () -> String): Int {
            var count = 0
            val cached = get { count++; delay(100); "menu" }
            List(2) { async { cached() } }.awaitAll()
            return count
        }
        assertEquals(2, loads { load -> DraftCache(load)::get })
        assertEquals(1, loads { load -> Cache(load)::get })
    }

    @Test fun saved_hours_and_what_is_left_of_them() {
        val week = Week(writingSaved = 5.0, extraReview = 2.0, extraRework = 1.5, toolCare = 0.5)
        assertEquals(1.0, week.netHours())
    }

    @Test fun more_changes_are_not_enough() {
        val before = Delivery(changesPerWeek = 40.0, changeFailPercent = 8.0, reviewHours = 6.0)
        assertEquals(Course.PAUSE, course(before, Delivery(64.0, 13.0, 7.0)))
        assertEquals(Course.FIX_THE_BOTTLENECK, course(before, Delivery(60.0, 8.0, 15.0)))
        assertEquals(Course.EXPAND, course(before, Delivery(52.0, 7.5, 7.0)))
    }

    @Test fun the_path_decides_how_carefully_we_look() {
        assertEquals(Care.NORMAL, careFor(listOf("feature/diary/DiaryScreen.kt")))
        assertEquals(Care.OWNER, careFor(listOf("feature/diary/DiaryScreen.kt", "data/sync/Outbox.kt")))
        assertEquals(Care.OWNER_AND_SECURITY, careFor(listOf("gradle/libs.versions.toml")))
        assertEquals(Care.OWNER_AND_SECURITY, careFor(listOf("app/src/main/AndroidManifest.xml", "docs/a.md")))
        assertEquals(Care.OWNER, careFor(listOf("AGENTS.md")))
    }
}
