package com.androidaccelerator.p07.ch01.tabs

import androidx.compose.runtime.mutableStateOf
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import org.junit.Assert.assertEquals
import org.junit.Test

/** No emulator, no Robolectric, no Compose rule. A back stack is a list. */
class NavigatorTest {
    private val stacks = Tab.entries.associateWith { NavBackStack<NavKey>(it.root) }
    private val navigator = Navigator(stacks, mutableStateOf(Tab.Menu))

    /** What lies on top of each other on the screen, from the bottom to the top. */
    private fun visible() = navigator.visibleTabs.flatMap { stacks.getValue(it) }

    @Test fun `1 a pancake opens on top of the menu, and back closes it`() {
        navigator.open(PancakeKey(1))
        assertEquals(listOf(MenuKey, PancakeKey(1)), visible())
        navigator.back()
        assertEquals(listOf(MenuKey), visible())
    }

    @Test fun `2 a double tap opens one screen`() {
        repeat(2) { navigator.open(PancakeKey(1)) }
        assertEquals(listOf(MenuKey, PancakeKey(1)), visible())
    }

    @Test fun `3 each tab remembers where you were`() {
        navigator.open(PancakeKey(1))
        navigator.select(Tab.Profile)
        assertEquals(ProfileKey, visible().last())
        navigator.select(Tab.Menu)
        assertEquals(listOf(MenuKey, PancakeKey(1)), visible())
    }

    @Test fun `4 a tap on the selected tab leads to its root`() {
        navigator.open(PancakeKey(1)); navigator.open(PayKey(1))
        navigator.select(Tab.Menu)
        assertEquals(listOf(MenuKey), visible())
    }

    @Test fun `5 back at the root of another tab leads to the menu tab`() {
        navigator.open(PancakeKey(1))
        navigator.select(Tab.Orders)
        navigator.back()
        assertEquals(Tab.Menu, navigator.tab)
        assertEquals(listOf(MenuKey, PancakeKey(1)), visible())
    }

    @Test fun `6 the root of the menu is never removed`() {
        repeat(3) { navigator.back() }
        assertEquals(listOf(MenuKey), visible())
    }

    @Test fun `7 after paying, no way leads back to the payment`() {
        navigator.select(Tab.Orders); navigator.open(OrderKey(7))
        navigator.select(Tab.Menu)
        navigator.open(PancakeKey(1)); navigator.open(PayKey(1))
        navigator.orderPlaced(101)
        assertEquals(listOf(MenuKey, OrdersKey, OrderKey(101)), visible())
    }
}
