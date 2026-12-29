package com.androidaccelerator.p08.ch01

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.os.Bundle
import android.view.View
import android.view.accessibility.AccessibilityManager
import android.view.accessibility.AccessibilityNodeInfo
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/** Asks the same questions as TalkBack, from the other side of the bridge. */
@RunWith(RobolectricTestRunner::class)
class BridgeTest {
    @get:Rule val rule = createComposeRule()

    private fun SemanticsNode.view(): View = (root as ViewRootForTest).view
    private fun SemanticsNode.info(): AccessibilityNodeInfo =
        view().accessibilityNodeProvider.createAccessibilityNodeInfo(id)!! // 👈 the semantics id is the virtual view id

    @Test fun `a composable arrives as an AccessibilityNodeInfo`() {
        var added = 0
        rule.setContent { CalmCard(Product("Blue mug", "$12"), {}, { added++ }, {}) }
        val node = rule.onNodeWithText("Blue mug").fetchSemanticsNode()
        val info = rule.runOnIdle { node.info() }
        assertEquals("Not a favorite", info.stateDescription)
        val add = info.actionList.first { it.label == "Add to cart" }
        rule.runOnIdle { node.view().accessibilityNodeProvider.performAction(node.id, add.id, Bundle.EMPTY) }
        assertEquals(1, added)
    }

    @Test fun `a switch arrives as something you can check`() {
        rule.setContent { SettingRow("Dark theme", true) {} }
        val info = rule.runOnIdle { rule.onNodeWithText("Dark theme").fetchSemanticsNode().info() }
        assertTrue(info.isCheckable)
        assertEquals("On", info.stateDescription) // from Compose, in the user's language
    }

    /** Compose only works out the reading order while a service is listening. */
    private fun turnOnAService() {
        val manager = ApplicationProvider.getApplicationContext<Context>().getSystemService(AccessibilityManager::class.java)
        shadowOf(manager).setEnabledAccessibilityServiceList(listOf(AccessibilityServiceInfo()))
        shadowOf(manager).setEnabled(true)
    }

    @Test fun `without groups, TalkBack reads through the middle of both columns`() {
        turnOnAService()
        rule.setContent { TwoColumns(grouped = false) }
        assertEquals(listOf("Pay now", "Pay later", "10 percent off", "Full price"), readingOrder())
    }

    @Test fun `with groups, one column after the other`() {
        turnOnAService()
        rule.setContent { TwoColumns(grouped = true) }
        assertEquals(listOf("Pay now", "10 percent off", "Pay later", "Full price"), readingOrder())
    }

    /** Follows the "comes before" links that Compose writes for TalkBack. */
    private fun readingOrder(): List<String> {
        val nodes = listOf("Pay now", "10 percent off", "Pay later", "Full price")
            .map { rule.onNodeWithText(it).fetchSemanticsNode() }
        return rule.runOnIdle {
            val next = nodes.associate { it.id to it.isBefore() }
            var id: Int? = nodes.single { it.id !in next.values }.id
            buildList {
                while (id != null) { add(nodes.single { it.id == id }.info().text.toString()); id = next[id] }
            }
        }
    }

    private fun SemanticsNode.isBefore(): Int? {
        val key = "android.view.accessibility.extra.EXTRA_DATA_TEST_TRAVERSALBEFORE_VAL"
        val info = info()
        view().accessibilityNodeProvider.addExtraDataToAccessibilityNodeInfo(id, info, key, null)
        return info.extras.getInt(key, -1).takeIf { it != -1 }
    }

    @Test fun `a painted view describes itself with a delegate`() {
        val stars = StarsView(ApplicationProvider.getApplicationContext())
        val info = AccessibilityNodeInfoCompat.wrap(stars.createAccessibilityNodeInfo())
        assertEquals("android.widget.SeekBar", info.className)
        assertEquals("3 of 5 stars", info.stateDescription)
        assertEquals(3f, info.rangeInfo!!.current)
        stars.performAccessibilityAction(AccessibilityNodeInfoCompat.ACTION_SCROLL_FORWARD, null)
        assertEquals(4, stars.stars)
    }
}
