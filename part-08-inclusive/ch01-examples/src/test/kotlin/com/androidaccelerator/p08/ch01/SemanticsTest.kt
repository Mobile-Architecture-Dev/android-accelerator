package com.androidaccelerator.p08.ch01

import android.content.Context
import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.test.core.app.ApplicationProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTouchHeightIsEqualTo
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SemanticsTest {
    @get:Rule val rule = createComposeRule()
    private val mug = Product("Blue mug", "$12")

    /** What a screen reader could stop at: the nodes of the merged tree that say or do something. */
    private fun stops(): List<String> {
        fun walk(node: SemanticsNode): List<String> {
            val c = node.config
            val said = c.getOrNull(SemanticsProperties.ContentDescription) ?: c.getOrNull(SemanticsProperties.Text)?.map { it.text }
            return listOfNotNull(said?.joinToString(", ")) + node.children.flatMap(::walk)
        }
        return walk(rule.onRoot().fetchSemanticsNode())
    }

    @Test fun `the chatty card has four stops`() {
        rule.setContent { ChattyCard(mug, {}, {}) }
        assertEquals(listOf("Blue mug", "$12", "♡", "Add"), stops())
    }

    @Test fun `the calm card has one stop, two actions, and still a button for fingers`() {
        var added = 0
        rule.setContent { CalmCard(mug, {}, { added++ }, {}) }
        assertEquals(listOf("Blue mug, $12"), stops())

        val card = rule.onNodeWithText("Blue mug").fetchSemanticsNode().config
        val actions = card[SemanticsActions.CustomActions]
        assertEquals(listOf("Add to cart", "Add favorite"), actions.map { it.label })
        assertEquals("open details", card[SemanticsActions.OnClick].label)
        rule.runOnIdle { actions.first().action() }
        assertEquals(1, added)
    }

    @Test fun `merging reads the texts, clearing replaces them`() {
        rule.setContent { Column { RatingApart(); RatingMerged(); RatingRewritten() } }
        assertEquals(listOf("4.8", "212 reviews", "4.8, 212 reviews", "Rated 4.8 out of 5, 212 reviews"), stops())
    }

    @Test fun `the whole row is the switch`() {
        var on = false
        rule.setContent { SettingRow("Dark theme", true) { on = it } }
        assertEquals(listOf("Dark theme"), stops())
        rule.onNodeWithText("Dark theme").assertIsOn().performClick()
        assertEquals(false, on)
    }

    @Test fun `a small box can be touched at 48 dp, but looks as small as before`() {
        rule.setContent { Box { Box(Modifier.testTag("x").size(20.dp).clickable {}) } }
        rule.onNodeWithTag("x").assertHeightIsEqualTo(20.dp).assertTouchHeightIsEqualTo(48.dp)
    }

    @Test fun `contrast - light gray on white is not enough`() {
        assertEquals(21f, contrast(Color.Black, Color.White), 0.01f)
        assertEquals(2.3f, contrast(Color(0xFFAAAAAA), Color.White), 0.05f)
        assertTrue(contrast(Color(0xFF767676), Color.White) >= 4.5f)
    }

    @Test fun `at 200 percent, small text doubles and huge text stays`() {
        val app = ApplicationProvider.getApplicationContext<Context>()
        with(Density(app.createConfigurationContext(Configuration().apply { fontScale = 2f }))) {
            assertEquals(26f, 14.sp.toDp().value, 0.1f) // almost twice as large
            assertEquals(36f, 24.sp.toDp().value, 0.1f)
            assertEquals(100f, 100.sp.toDp().value, 0.1f) // not larger at all
        }
    }
}
