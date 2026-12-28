package com.androidaccelerator.p02.ch07.search

import kotlinx.coroutines.CoroutineDispatcher
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.TestFactory
import kotlin.test.Test
import kotlin.test.assertTrue

/** Tests your tests: it runs them against five broken ViewModels. Each one has to make a test fail. */
class BugHuntTest {
    @TestFactory
    fun `your tests find`(): List<DynamicTest> = Bug.entries.map { bug ->
        dynamicTest(bug.name) {
            val failed = tests().filter { test -> runCatching { run(test, bug) }.isFailure }
            assertTrue(failed.isNotEmpty(), "$bug survived. All your tests are green, although the ViewModel is broken.")
        }
    }

    @Test fun `your tests are green without a bug`() = tests().forEach { run(it, bug = null) }

    private fun tests() = SearchViewModelTest::class.java.methods.filter { it.isAnnotationPresent(Test::class.java) }

    private fun run(test: java.lang.reflect.Method, bug: Bug?) {
        val suite = object : SearchViewModelTest() {
            override fun create(api: SearchApi, io: CoroutineDispatcher) = BrokenViewModel(bug, api, io)
        }
        suite.setUp()
        try { test.invoke(suite) } finally { suite.tearDown() }
    }
}
