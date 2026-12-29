package com.androidaccelerator.p08.ch01

import androidx.activity.ComponentActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.test.junit4.accessibility.enableAccessibilityChecks
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.tryPerformAccessibilityChecks
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The trap: with Robolectric, the checks look at nothing and everything is green. The real test is in androidTest. */
@RunWith(RobolectricTestRunner::class)
class ScannerOnTheJvmTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    @Test fun `a button without a name passes here, although it shouldn't`() {
        rule.setContent { Box(Modifier.size(50.dp).clickable {}.semantics { contentDescription = "" }) }
        rule.enableAccessibilityChecks()
        rule.onRoot().tryPerformAccessibilityChecks()
    }
}
