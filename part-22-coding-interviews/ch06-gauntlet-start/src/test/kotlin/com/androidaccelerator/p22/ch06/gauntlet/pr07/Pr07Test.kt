package com.androidaccelerator.p22.ch06.gauntlet.pr07

import androidx.lifecycle.SavedStateHandle
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class Pr07Test {
    @Test fun `the text survives the process`() {
        val saved = SavedStateHandle()
        FeedbackViewModel(saved).onText("Dear team")
        assertEquals("Dear team", FeedbackViewModel(saved).text.value)
    }
}
