package com.androidaccelerator.p22.ch04.drills.chat

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ChatScreenTest {
    @get:Rule val rule = createComposeRule()

    @Test fun `a failed message says so, and can be tapped`() {
        val retried = mutableListOf<String>()
        rule.setContent { ChatScreen(ChatState(listOf(Message("7", "Hi", Status.FAILED))), {}, {}, { retried += it }) }
        rule.onNodeWithText("Not sent. Tap to try again").performClick()
        assertEquals(listOf("7"), retried)
    }
}
