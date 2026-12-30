package com.androidaccelerator.p16.lint

import com.android.tools.lint.checks.infrastructure.LintDetectorTest.kotlin
import com.android.tools.lint.checks.infrastructure.LintDetectorTest.manifest
import com.android.tools.lint.checks.infrastructure.TestFile
import com.android.tools.lint.checks.infrastructure.TestLintTask.lint
import com.android.tools.lint.detector.api.Issue
import org.junit.Test

/** Lint tests are small source files as text. There's no phone and no app. */
class TeamRulesTest {
    /** Lint needs to know what `Dispatchers` is, but not what it does. */
    private val coroutines = kotlin(
        """
        package kotlinx.coroutines
        class CoroutineDispatcher
        object Dispatchers { val IO = CoroutineDispatcher(); val Default = CoroutineDispatcher(); val Main = CoroutineDispatcher() }
        suspend fun <T> withContext(context: CoroutineDispatcher, block: suspend () -> T): T = block()
        """,
    ).indented()

    private fun check(issue: Issue, vararg files: TestFile) = lint().files(*files).issues(issue).allowMissingSdk().run()

    @Test
    fun `a dispatcher in the middle of a class is reported`() {
        check(
            HardcodedDispatcherDetector.ISSUE, coroutines,
            kotlin(
                """
                package shop
                import kotlinx.coroutines.Dispatchers
                import kotlinx.coroutines.withContext
                class Repo { suspend fun load() = withContext(Dispatchers.IO) { 1 } }
                """,
            ).indented(),
        ).expectErrorCount(1).expectContains("Take the dispatcher as a parameter")
    }

    @Test
    fun `the default of a parameter is fine`() {
        check(
            HardcodedDispatcherDetector.ISSUE, coroutines,
            kotlin(
                """
                package shop
                import kotlinx.coroutines.CoroutineDispatcher
                import kotlinx.coroutines.Dispatchers
                import kotlinx.coroutines.withContext
                class Repo(private val io: CoroutineDispatcher = Dispatchers.IO) { suspend fun load() = withContext(io) { 1 } }
                """,
            ).indented(),
        ).expectClean()
    }

    @Test
    fun `somebody else's IO is not our business`() {
        check(HardcodedDispatcherDetector.ISSUE, coroutines, kotlin("package shop\nobject Pins { val IO = 7 }\nval pin = Pins.IO")).expectClean()
    }

    @Test
    fun `an open door without a reason`() {
        check(
            ExportedReasonDetector.ISSUE,
            manifest(
                """
                <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="shop">
                  <application>
                    <activity android:name=".Main" android:exported="true"><intent-filter>
                      <category android:name="android.intent.category.LAUNCHER"/></intent-filter></activity>
                    <!-- The partner app opens the parcel tracking. See ADR 12. -->
                    <activity android:name=".Tracking" android:exported="true"/>
                    <service android:name=".Sync" android:exported="true"/>
                  </application>
                </manifest>
                """,
            ).indented(),
        ).expectWarningCount(1).expectContains(".Sync")
    }
}
