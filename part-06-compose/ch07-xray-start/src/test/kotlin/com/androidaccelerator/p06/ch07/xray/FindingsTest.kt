package com.androidaccelerator.p06.ch07.xray

import androidx.compose.runtime.currentComposer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.lang.reflect.Method

@RunWith(RobolectricTestRunner::class)
class FindingsTest {
    @get:Rule val rule = createComposeRule()

    private fun method(name: String): Method =
        Class.forName("com.androidaccelerator.p06.ch07.xray.PriceTagKt").declaredMethods.single { it.name == name }

    /** Each method that the bytecode calls has its name in the class file. */
    private fun isInClassFile(text: String): Boolean {
        val bytes = method("PriceTag").declaringClass.getResourceAsStream("PriceTagKt.class")!!.readBytes()
        return text in String(bytes, Charsets.ISO_8859_1)
    }

    @Test fun `1 - the parameters`() =
        assertEquals(method("PriceTag").parameterTypes.map { it.simpleName }, Findings.priceTagParameters)

    @Test fun `2 - the default mask`() {
        val call = method("PriceTag")
        rule.setContent { call.invoke(null, "Pizza", 999, {}, currentComposer, 0, Findings.defaultMask) }
        rule.onNodeWithText("Pizza: 0.00").assertIsDisplayed()                // 999 was ignored
    }

    @Test fun `3 - the groups`() {
        assertEquals("startRestartGroup", Findings.priceTagStart)
        assertTrue("that's not in the class file", isInClassFile("startRestartGroup"))
        assertEquals("a call of startReplaceGroup", isInClassFile("startReplaceGroup"), Findings.totalStart != null)
    }

    @Test fun `4 - remember`() {
        var name by mutableStateOf("a")
        formatted = 0
        rule.setContent { PriceTag(name, 1230, onClick = {}) }
        rule.runOnIdle { name = "b" }
        rule.runOnIdle { name = "c" }
        rule.onNodeWithText("c: 12.30").assertIsDisplayed()
        assertEquals(formatted, Findings.formatRuns)
    }

    @Test fun `5 - skipping`() {
        var tick by mutableIntStateOf(0)
        var parentRuns = 0
        val onClick = {}
        rule.setContent { tick; parentRuns++; PriceTag("Pizza", 1230, onClick) }
        rule.runOnIdle { bodyRuns = 0; tick++ }
        rule.waitForIdle()
        assertEquals(2, parentRuns)
        assertEquals(bodyRuns > 0, Findings.runsWithSameArguments)
    }
}
