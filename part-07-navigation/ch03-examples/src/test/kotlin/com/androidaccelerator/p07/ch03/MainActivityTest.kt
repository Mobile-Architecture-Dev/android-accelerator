package com.androidaccelerator.p07.ch03

import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.core.net.toUri
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MainActivityTest {
    @get:Rule val rule = createEmptyComposeRule()

    private fun link(uri: String) = Intent(Intent.ACTION_VIEW, uri.toUri())
        .setClass(ApplicationProvider.getApplicationContext<Context>(), MainActivity::class.java)

    @Test fun `a rotation doesn't open the link again`() {
        ActivityScenario.launch<MainActivity>(link("https://pizza.example.com/orders/42")).use { scenario ->
            rule.onNodeWithText("Order 42").assertIsDisplayed()
            scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            rule.onNodeWithText("Home").assertIsDisplayed()
            scenario.recreate()
            rule.onNodeWithText("Home").assertIsDisplayed()
        }
    }

    @Test fun `an unknown link opens the app at Home`() {
        ActivityScenario.launch<MainActivity>(link("https://pizza.example.com/orders/abc")).use {
            rule.onNodeWithText("Home").assertIsDisplayed()
        }
    }
}
