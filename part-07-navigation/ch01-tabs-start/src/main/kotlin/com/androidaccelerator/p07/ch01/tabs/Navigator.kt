package com.androidaccelerator.p07.ch01.tabs

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

/**
 * All navigation rules of the app, without any UI.
 *
 * Each tab has a stack of its own. The bottom of a stack is the root screen of the tab.
 */
@Stable
class Navigator(
    private val stacks: Map<Tab, NavBackStack<NavKey>>,
    tabState: MutableState<Tab>,
) {
    var tab by tabState
        private set

    /** The tabs whose screens lie on top of each other. The last one is visible. */
    val visibleTabs: List<Tab> get() = listOf(Tab.Menu) // TODO

    fun open(key: NavKey) {
        stacks.getValue(Tab.Menu).add(key) // TODO: which stack? And what about a double tap?
    }

    fun select(newTab: Tab) {
        tab = newTab // TODO: and if it's the selected one already?
    }

    fun back() {
        stacks.getValue(Tab.Menu).removeLastOrNull() // TODO: what happens at the root?
    }

    fun orderPlaced(orderId: Int) {
        open(OrderKey(orderId)) // TODO: "back" must not lead to the payment
    }
}
