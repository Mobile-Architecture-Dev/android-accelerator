package com.androidaccelerator.p06.ch05.tokens

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BannerTest {
    @get:Rule val rule = createComposeRule()

    private fun open(dark: Boolean) = rule.setContent { ShopTheme(dark) { OrderScreen() } }
    private fun background() = rule.onNodeWithTag("banner").captureToImage().toPixelMap()[2, 2]

    private fun textColor(text: String): Color {
        val results = mutableListOf<TextLayoutResult>()
        rule.onNodeWithText(text).performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
        return results.single().layoutInput.style.color
    }

    @Test fun `everything is still there`() {
        open(dark = false)
        rule.onNodeWithText("Your address is missing").assertIsDisplayed()
        rule.onNodeWithText("Add it").assertIsDisplayed()
    }

    @Test fun `light - white on the warning color`() {
        open(dark = false)
        assertEquals(Color(0xFF9A4600), background())
    }

    @Test fun `dark - the pair changes`() {
        open(dark = true)
        assertEquals(Color(0xFFFFB787), background())
    }

    @Test fun `the text can be read`() {
        open(dark = false)
        val (a, b) = listOf(background(), textColor("Your address is missing")).map { it.luminance() + 0.05f }.sorted()
        assertTrue("contrast is ${b / a}, it should be 4.5 or more", b / a >= 4.5f)
    }

    @Test fun `spaces come from the scale`() {
        open(dark = false)
        val banner = rule.onNodeWithTag("banner").getUnclippedBoundsInRoot()
        val text = rule.onNodeWithText("Your address is missing").getUnclippedBoundsInRoot()
        val action = rule.onNodeWithText("Add it").getUnclippedBoundsInRoot()
        assertEquals(16.dp, text.left - banner.left)
        assertEquals(8.dp, action.top - text.bottom)
    }
}
