package com.androidaccelerator.p07.ch01.tabs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay

// You don't have to change anything in this file.

@Composable
fun PancakeApp() {
    val stacks = Tab.entries.associateWith { rememberNavBackStack(it.root) }
    val tabState = rememberSaveable { mutableStateOf(Tab.Menu) }
    val navigator = remember { Navigator(stacks, tabState) }

    // Each stack is decorated on its own, also while it's invisible. So its screens keep their state.
    val entries: Map<Tab, List<NavEntry<NavKey>>> = stacks.mapValues { (_, stack) ->
        rememberDecoratedNavEntries(
            backStack = stack,
            entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator()),
            entryProvider = pancakeScreens(navigator),
        )
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                for (tab in Tab.entries) {
                    NavigationBarItem(
                        selected = tab == navigator.tab,
                        onClick = { navigator.select(tab) },
                        icon = {},
                        label = { Text(tab.name) },
                    )
                }
            }
        },
    ) { padding ->
        NavDisplay(
            entries = navigator.visibleTabs.flatMap { entries.getValue(it) },
            modifier = Modifier.padding(padding),
            onBack = navigator::back,
        )
    }
}

private fun pancakeScreens(navigator: Navigator) = entryProvider<NavKey> {
    entry<MenuKey> {
        Column {
            Text("Our pancakes")
            for (id in 1..3) Button({ navigator.open(PancakeKey(id)) }) { Text("Pancake $id") }
        }
    }
    entry<PancakeKey> { key ->
        var syrup by rememberSaveable { mutableIntStateOf(0) }
        Column {
            Text("Pancake ${key.id}, syrup: $syrup")
            Button({ syrup++ }) { Text("More syrup") }
            Button({ navigator.open(PayKey(key.id)) }) { Text("Order") }
        }
    }
    entry<PayKey> { key -> Button({ navigator.orderPlaced(orderId = 100 + key.id) }) { Text("Pay") } }
    entry<OrdersKey> { Text("Your orders") }
    entry<OrderKey> { key -> Text("Order ${key.id} is in the pan") }
    entry<ProfileKey> { Text("Your profile") }
}
