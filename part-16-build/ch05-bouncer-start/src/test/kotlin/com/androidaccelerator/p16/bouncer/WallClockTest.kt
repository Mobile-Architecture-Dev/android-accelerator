package com.androidaccelerator.p16.bouncer

import com.android.tools.lint.checks.infrastructure.LintDetectorTest.java
import com.android.tools.lint.checks.infrastructure.LintDetectorTest.kotlin
import com.android.tools.lint.checks.infrastructure.TestFile
import com.android.tools.lint.checks.infrastructure.TestLintTask.lint
import com.android.tools.lint.checks.infrastructure.TestMode
import com.android.tools.lint.detector.api.TextFormat
import org.junit.Assert.assertTrue
import org.junit.Test

class WallClockTest {
    private fun check(vararg files: TestFile) = lint().files(*files).issues(WallClockDetector.ISSUE).allowMissingSdk().run()

    private fun shop(code: String) = kotlin("package shop\nimport java.time.*\n$code")

    @Test fun `1 now() without a clock doesn't get in`() {
        check(shop("class Sale { fun isOver(end: Instant) = Instant.now() > end }")).expectErrorCount(1)
        check(shop("class Sale { fun today() = LocalDate.now() }")).expectErrorCount(1)
    }

    @Test fun `2 neither does its older brother`() {
        check(shop("class Sale { val start = System.currentTimeMillis() }")).expectErrorCount(1)
    }

    @Test fun `3 with a clock, welcome`() {
        check(shop("class Sale(private val clock: Clock) { fun isOver(end: Instant) = Instant.now(clock) > end }")).expectClean()
    }

    @Test fun `4 a time zone isn't a clock`() {
        check(shop("""class Sale { fun today() = LocalDate.now(ZoneId.of("UTC")) }""")).expectErrorCount(1)
    }

    @Test fun `5 a guest with the same name isn't thrown out`() {
        check(shop("object Weather { fun now() = 21 }\nval temperature = Weather.now()")).expectClean()
        check(shop("object System { fun currentTimeMillis() = 21 }\nval t = shop.System.currentTimeMillis()")).expectClean()
    }

    @Test fun `6 Java has the same rules`() {
        check(java("package shop;\nclass Old { long t = System.currentTimeMillis(); }")).expectErrorCount(1)
    }

    @Test fun `7 the bouncer offers help, and doesn't only say no`() {
        lint().files(shop("class Sale(private val clock: Clock) { fun start() = Instant.now() }"))
            .issues(WallClockDetector.ISSUE).allowMissingSdk().testModes(TestMode.DEFAULT).run()
            .expectFixDiffs(
                """
                Fix for src/shop/Sale.kt line 3: Use the clock:
                @@ -3 +3
                - class Sale(private val clock: Clock) { fun start() = Instant.now() }
                + class Sale(private val clock: Clock) { fun start() = Instant.now(clock) }
                """,
            )
    }

    @Test fun `8 the explanation says why, and what to do`() {
        val text = WallClockDetector.ISSUE.getExplanation(TextFormat.TEXT)
        assertTrue("Say why: what can't a test do?", "test" in text)
        assertTrue("Say what to do instead", "Clock" in text)
    }
}
