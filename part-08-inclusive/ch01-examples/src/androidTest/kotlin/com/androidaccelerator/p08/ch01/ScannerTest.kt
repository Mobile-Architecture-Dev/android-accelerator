package com.androidaccelerator.p08.ch01

import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.test.junit4.accessibility.enableAccessibilityChecks
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.tryPerformAccessibilityChecks
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.android.apps.common.testing.accessibility.framework.AccessibilityCheckResult.AccessibilityCheckResultType
import com.google.android.apps.common.testing.accessibility.framework.integrations.espresso.AccessibilityValidator
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Needs a device or an emulator. What the scanner finds, and what it doesn't. */
@RunWith(AndroidJUnit4::class)
class ScannerTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    /** The first line of the complaint, or null if the scanner is content. */
    private fun scan(content: @Composable () -> Unit): String? {
        rule.setContent { MaterialTheme { Surface(Modifier.fillMaxSize()) { Box(contentAlignment = Alignment.Center) { content() } } } }
        rule.enableAccessibilityChecks(AccessibilityValidator().setThrowExceptionFor(AccessibilityCheckResultType.WARNING))
        return try { rule.onRoot().tryPerformAccessibilityChecks(); null } catch (e: Exception) { e.message.orEmpty() }
    }

    @Test fun findsAButtonWithoutAName() {
        val found = scan { Box(Modifier.size(50.dp).background(Color.Gray).clickable {}.semantics { contentDescription = "" }) }
        assertTrue("$found", "may not have a label readable by screen readers" in found.orEmpty())
    }

    @Test fun findsPaleText() {
        val found = scan { Box(Modifier.size(300.dp).background(Color(0xFFFAFBFC))) { Text("Hello", color = Color(0xFFB0B1B2)) } }
        assertTrue("$found", "contrast" in found.orEmpty())
    }

    /** Compose makes small targets touchable at 48 dp, and reports them that way. */
    @Test fun isContentWithASmallButton() =
        assertNull(scan { Box(Modifier.size(20.dp).background(Color.Gray).clickable {}.semantics { contentDescription = "Close" }) })

    @Test fun isContentWithANonsenseName() =
        assertNull(scan { Box(Modifier.size(50.dp).background(Color.Gray).clickable {}.semantics { contentDescription = "ic_cart_24" }) })

    /** Four stops, a "black heart", and still not a word of complaint. That's why you listen for yourself. */
    @Test fun isContentWithTheChattyCard() =
        assertNull(scan { ChattyCard(Product("Blue mug", "12"), {}, {}) })
}
