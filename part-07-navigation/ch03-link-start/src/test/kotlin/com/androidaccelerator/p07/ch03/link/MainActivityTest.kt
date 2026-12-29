package com.androidaccelerator.p07.ch03.link

import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.core.net.toUri
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MainActivityTest {
    @get:Rule val rule = createEmptyComposeRule()

    @Before fun logOut() { MainActivity.session.isLoggedIn = false }

    private fun link(path: String) = Intent(Intent.ACTION_VIEW, "https://late.example.com/$path".toUri())
        .setClass(ApplicationProvider.getApplicationContext<Context>(), MainActivity::class.java)

    @Test fun `8 the way survives the end of the process`() {
        ActivityScenario.launch<MainActivity>(link("orders/42")).use { scenario ->
            rule.onNodeWithText("It's me").assertIsDisplayed()
            scenario.recreate() // saves, destroys, restores. Like after a visit to the password manager
            rule.onNodeWithText("It's me").performClick()
            rule.onNodeWithText("Order 42").assertIsDisplayed()
        }
    }

    @Test fun `9 a rotation doesn't open the link a second time`() {
        ActivityScenario.launch<MainActivity>(link("dishes/7")).use { scenario ->
            rule.onNodeWithText("Dish 7").assertIsDisplayed()
            scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            rule.onNodeWithText("Home").assertIsDisplayed()
            scenario.recreate()
            rule.onNodeWithText("Home").assertIsDisplayed()
        }
    }

    @Test fun `10 a link also arrives when the app is open already`() {
        Robolectric.buildActivity(MainActivity::class.java, link("dishes/7")).setup().use { activity ->
            rule.onNodeWithText("Dish 7").assertIsDisplayed()
            activity.newIntent(link("dishes/8"))
            rule.onNodeWithText("Dish 8").assertIsDisplayed()
        }
    }
}
