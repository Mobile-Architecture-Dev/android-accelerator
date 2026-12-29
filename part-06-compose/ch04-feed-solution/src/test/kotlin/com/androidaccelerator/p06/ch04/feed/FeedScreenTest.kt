package com.androidaccelerator.p06.ch04.feed

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performSemanticsAction
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FeedScreenTest {
    @get:Rule val rule = createComposeRule()
    private var feed by mutableStateOf(sample)

    @Before fun open() {
        Runs.rows.clear()
        Runs.sorts = 0
        rule.setContent { FeedScreen(feed, onLike = {}) }
        rule.waitForIdle()
    }

    private fun scrollBy(px: Float) {
        rule.onNodeWithTag("feed").performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, px) }
        rule.waitForIdle()
    }

    @Test fun `scrolling doesn't sort again`() {
        repeat(5) { scrollBy(30f) }
        assertEquals(1, Runs.sorts)
    }

    @Test fun `a new post on top only runs its own row`() {
        rule.runOnIdle { Runs.rows.clear(); feed = listOf(sample.first(), Post("new", "Fresh", minutes = 59)) + sample.drop(1) }
        rule.waitForIdle()
        assertEquals(listOf("new"), Runs.rows.distinct())
    }

    @Test fun `a like stays with its post`() {
        rule.onNodeWithText("♡ Monday, post 17").performClick()            // the first one: minute 59
        rule.runOnIdle { feed = listOf(sample.first(), Post("new", "Fresh", minutes = 59)) + sample.drop(1) }
        rule.onNodeWithText("♥ Monday, post 17").assertIsDisplayed()
        rule.onNodeWithText("♡ Fresh").assertExists()
    }

    @Test fun `a like survives a long scroll`() {
        rule.onNodeWithText("♡ Monday, post 17").performClick()
        rule.onNodeWithTag("feed").performScrollToIndex(60)
        rule.onNodeWithTag("feed").performScrollToIndex(0)
        rule.onNodeWithText("♥ Monday, post 17").assertIsDisplayed()
    }

    @Test fun `the day stays at the top while its posts are there`() {
        val top = rule.onNodeWithTag("day Monday").getUnclippedBoundsInRoot().top
        scrollBy(400f)
        assertEquals(top, rule.onNodeWithTag("day Monday").getUnclippedBoundsInRoot().top)
    }

    @Test fun `the counter still counts`() {
        rule.onNodeWithTag("feed").performScrollToIndex(12)
        rule.onNodeWithText("12 read", substring = true).assertIsDisplayed()
    }
}
