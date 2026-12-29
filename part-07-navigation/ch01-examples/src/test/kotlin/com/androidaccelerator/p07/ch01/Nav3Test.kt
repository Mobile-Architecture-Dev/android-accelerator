package com.androidaccelerator.p07.ch01

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class Nav3Test {
    @get:Rule val rule = createComposeRule()
    private lateinit var stack: NavBackStack<NavKey>

    @Before fun clean() = PizzaDetailsViewModel.log.clear()

    private fun tap(text: String) = rule.onNodeWithText(text).performClick()

    @Composable private fun App() {
        stack = rememberNavBackStack(MenuKey)
        PizzaApp(stack)
    }

    @Test fun `navigating means changing a list`() {
        rule.setContent { App() }
        tap("Open pizza 2")
        assertEquals(listOf(MenuKey, PizzaKey(2)), stack.toList())
        rule.runOnIdle { stack.removeLastOrNull() }
        rule.onNodeWithText("Menu").assertIsDisplayed()
    }

    @Test fun `the stack survives process death`() {
        val tester = StateRestorationTester(rule)
        tester.setContent { App() }
        tap("Open pizza 2"); tap("Pick a topping"); tap("Olives")
        tester.emulateSavedInstanceStateRestore()
        rule.onNodeWithText("Pizza 2 with Olives").assertIsDisplayed()
        assertEquals(listOf(MenuKey, PizzaKey(2)), stack.toList())
    }

    @Test fun `a dialog is an entry too, and sends its result back`() {
        rule.setContent { App() }
        tap("Open pizza 2"); tap("Pick a topping")
        assertEquals(listOf(MenuKey, PizzaKey(2), ToppingKey), stack.toList())
        tap("Pineapple")
        rule.onNodeWithText("Pizza 2 with Pineapple").assertIsDisplayed()
    }

    @Test fun `a ViewModel lives as long as its entry`() {
        rule.setContent { App() }
        tap("Open pizza 2")
        rule.runOnIdle { stack.add(PizzaKey(3)) }
        rule.onNodeWithText("Pizza 3 with nothing").assertIsDisplayed()
        assertEquals(emptyList<String>(), PizzaDetailsViewModel.log)
        rule.runOnIdle { stack.removeLastOrNull() }
        rule.waitForIdle()
        assertEquals(listOf("pizza 3 cleared"), PizzaDetailsViewModel.log)
    }

    @Composable private fun WithoutViewModelDecorator() {
        stack = rememberNavBackStack(PizzaKey(1))
        NavDisplay(stack, entryProvider = entryProvider {
            entry<PizzaKey> { key ->
                val viewModel = viewModel { PizzaDetailsViewModel(key.id) }
                Text("Asked for ${key.id}, got ${viewModel.id}")
            }
        })
    }

    @Test fun `without the decorator, all pizzas share one ViewModel`() {
        rule.setContent { WithoutViewModelDecorator() }
        rule.runOnIdle { stack.add(PizzaKey(2)) }
        rule.onNodeWithText("Asked for 2, got 1").assertIsDisplayed()
    }

    data object Forgotten : NavKey // no @Serializable

    @Test fun `a key without Serializable crashes at the first save, not before`() {
        val tester = StateRestorationTester(rule)
        tester.setContent {
            stack = rememberNavBackStack(MenuKey)
            NavDisplay(stack, entryProvider = entryProvider {
                entry<MenuKey> { Text("Menu") }
                entry<Forgotten> { Text("Works on my machine") }
            })
        }
        rule.runOnIdle { stack.add(Forgotten) }
        rule.onNodeWithText("Works on my machine").assertIsDisplayed()
        val e = assertThrows(Throwable::class.java) { tester.emulateSavedInstanceStateRestore() }
        println("FORGOTTEN: $e")
    }

    @Test fun `modules only know each other's keys`() {
        rule.setContent { ModularApp(setOf(profileEntries, orderEntries), start = ProfileKey("bo")) }
        tap("Last order")
        rule.onNodeWithText("Order o-1").assertIsDisplayed()
        tap("Ordered by Bo")
        rule.onNodeWithText("Profile of bo").assertIsDisplayed()
    }

    @Test fun `a feature that isn't installed is a crash`() {
        val e = assertThrows(IllegalStateException::class.java) {
            rule.setContent { ModularApp(setOf(profileEntries), start = OrderKey("o-1")) }
        }
        println("UNKNOWN: ${e.message}")
    }
}
