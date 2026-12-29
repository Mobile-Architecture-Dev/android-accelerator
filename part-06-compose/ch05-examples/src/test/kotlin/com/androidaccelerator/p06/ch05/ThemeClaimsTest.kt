package com.androidaccelerator.p06.ch05

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class ThemeClaimsTest {
    @get:Rule val rule = createComposeRule()

    private fun <T> read(content: @Composable () -> T): T {
        var result: Result<T>? = null
        rule.setContent { result = Result.success(content()) }
        rule.waitForIdle()
        return result!!.getOrThrow()
    }

    @Test fun `the default folder`() {
        rule.setContent { Greeting("Ada", mails = 1) }
        rule.onNodeWithText("1 new mail").assertIsDisplayed()
        assertEquals(16.dp, rule.onNodeWithTag("hello").getUnclippedBoundsInRoot().left)
    }

    @Config(qualifiers = "de-w400dp-h800dp-mdpi")
    @Test fun `German device`() {
        rule.setContent { Greeting("Ada", mails = 3) }
        rule.onNodeWithText("Hallo Ada").assertIsDisplayed()
        rule.onNodeWithText("3 neue Mails").assertIsDisplayed()
    }

    @Config(qualifiers = "de-sw600dp-w600dp-h800dp-mdpi")
    @Test fun `each resource is looked up for itself`() {
        rule.setContent { Greeting("Ada", mails = 3) }                 // text from -de, margin from -sw600dp
        rule.onNodeWithText("Hallo Ada").assertIsDisplayed()
        assertEquals(32.dp, rule.onNodeWithTag("hello").getUnclippedBoundsInRoot().left)
    }

    @Test fun `a Surface sets the matching text color`() {
        var inside = Color.Unspecified
        var expected = Color.Unspecified
        rule.setContent {
            AppTheme(dark = false) {
                expected = MaterialTheme.colorScheme.onPrimary
                Surface(color = MaterialTheme.colorScheme.primary) { inside = LocalContentColor.current }
            }
        }
        rule.runOnIdle { assertEquals(expected, inside) }
    }

    @Test fun `with an own color, Surface doesn't know the partner`() {
        var before = Color.Unspecified
        var inside = Color.Unspecified
        rule.setContent {
            AppTheme(dark = false) {
                before = LocalContentColor.current
                Surface(color = AppTheme.status.success) { inside = LocalContentColor.current }
            }
        }
        rule.runOnIdle { assertEquals(before, inside) }
    }

    @Test fun `own tokens follow the theme, and shout if it's missing`() {
        val colors = read { var c: Color? = null; AppTheme(dark = true) { c = AppTheme.status.success }; c!! }
        assertTrue(colors.luminance() > 0.5f)
    }

    @Test fun `without the theme, there's an error and not a wrong color`() {
        assertThrows(IllegalStateException::class.java) { rule.setContent { AppTheme.status }; rule.waitForIdle() }
    }

    @Test fun `the slot gets its style from the system`() {
        val styles = mutableListOf<Any>()
        rule.setContent {
            AppTheme { AppChip(onClick = {}) { styles += LocalTextStyle.current.fontSize; Text("New") } }
        }
        rule.runOnIdle { assertEquals(14.sp, styles.first()) }
    }

    @Test fun `large text grows less than small text`() {
        RuntimeEnvironment.setFontScale(2f)
        val sizes = read { with(LocalDensity.current) { listOf(12, 16, 24, 34, 57, 100).associateWith { it.sp.toPx() } } }
        println("> font scale 2.0, sp to px: $sizes")
        assertEquals(24f, sizes.getValue(12), 0.1f)
        assertTrue(sizes.getValue(100) < 105f)
    }
}
