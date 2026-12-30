package com.androidaccelerator.p13.ch02.inspector

import androidx.room3.migration.Migration
import java.lang.reflect.Method
import kotlin.test.Test
import kotlin.test.assertTrue
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.TestFactory

/** Tests your tests. You don't have to change anything here. */
class InspectorTest {
    @TestFactory
    fun `your tests notice`(): List<DynamicTest> = Bug.entries.map { bug ->
        dynamicTest(bug.name) { assertTrue(red(bug).isNotEmpty(), "$bug: all your tests are still green") }
    }

    @Test fun `without a bug, your tests are green`() {
        assertTrue(testsOf(SearchViewModelTest::class.java).isNotEmpty() && testsOf(MigrationTest::class.java).isNotEmpty(), "Write the first tests")
        assertTrue(red(null).isEmpty(), "Red without a bug: ${red(null)}")
    }

    private fun red(bug: Bug?): List<String> = when {
        bug == null -> redIn(SearchViewModelTest::class.java) { SearchViewModelTest() } + redIn(MigrationTest::class.java) { MigrationTest() }
        bug.name.startsWith("MIGRATION") -> redIn(MigrationTest::class.java) {
            object : MigrationTest() { override val migration: Migration = brokenMigration(bug) }
        }
        else -> redIn(SearchViewModelTest::class.java) {
            object : SearchViewModelTest() { override fun create(books: Books) = BrokenViewModel(books, bug) }
        }
    }

    private fun <T : InspectedTest> redIn(type: Class<T>, create: () -> T) = testsOf(type).filter { test ->
        val suite = create()
        suite.before()
        try { runCatching { test.invoke(suite) }.isFailure } finally { suite.after() }
    }.map { it.name }

    private fun testsOf(type: Class<*>): List<Method> = type.methods.filter { it.isAnnotationPresent(Test::class.java) }
}
