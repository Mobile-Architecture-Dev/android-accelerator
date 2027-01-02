package com.androidaccelerator.p22.ch04.drills.catalog

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CatalogScreenTest {
    @get:Rule val rule = createComposeRule()

    @Test fun `no network has a way out`() {
        var retries = 0
        rule.setContent { CatalogScreen(CatalogState(results = Results.Failed), {}, {}, {}, { retries++ }) }
        rule.onNodeWithText("Retry").performClick()
        assertEquals(1, retries)
    }

    @Test fun `the end of the list asks for more`() {
        var asked = 0
        val content = Results.Content(List(3) { Product("$it", "Lamp $it", 1999, true) }, hasMore = true)
        rule.setContent { CatalogScreen(CatalogState(results = content), {}, {}, { asked++ }, {}) }
        rule.onNodeWithText("Lamp 2").assertIsDisplayed()
        assertEquals(1, asked)
    }

    @Test fun `loading has a name`() {
        rule.setContent { CatalogScreen(CatalogState(), {}, {}, {}, {}) }
        rule.onNodeWithContentDescription("Loading products").assertIsDisplayed()
    }
}
