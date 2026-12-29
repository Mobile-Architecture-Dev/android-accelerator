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

    private val current get() = stacks.getValue(tab)

    /** The tabs whose screens lie on top of each other. The last one is visible. */
    val visibleTabs: List<Tab> get() = if (tab == Tab.Menu) listOf(Tab.Menu) else listOf(Tab.Menu, tab)

    fun open(key: NavKey) {
        if (current.last() != key) current.add(key)
    }

    fun select(newTab: Tab) {
        if (newTab == tab) current.popToRoot() else tab = newTab
    }

    fun back() {
        when {
            current.size > 1 -> current.removeAt(current.lastIndex)
            tab != Tab.Menu -> tab = Tab.Menu
            // The root of the menu: not our business. The system closes the app
        }
    }

    fun orderPlaced(orderId: Int) {
        stacks.getValue(Tab.Menu).popToRoot()
        stacks.getValue(Tab.Orders).popToRoot()
        tab = Tab.Orders
        open(OrderKey(orderId))
    }

    private fun NavBackStack<NavKey>.popToRoot() {
        while (size > 1) removeAt(lastIndex)
    }
}
