package com.androidaccelerator.p09.ch02

import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.lifecycle.viewmodel.compose.viewModel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ScopeTest {
    @get:Rule val rule = createComposeRule()

    @Test fun `an owner of its own lives as long as its place on the screen`() {
        PageViewModel.next = 1; PageViewModel.cleared.clear()
        var show by mutableStateOf(true)
        rule.setContent {
            if (show) OwnerFor { Text("own ${viewModel<PageViewModel>().id}") }
            Text("shared ${viewModel<PageViewModel>().id}")
        }
        rule.onNodeWithText("own 1").assertExists(); rule.onNodeWithText("shared 2").assertExists()
        show = false
        rule.waitForIdle()
        assertEquals(listOf(1), PageViewModel.cleared)
    }
}
