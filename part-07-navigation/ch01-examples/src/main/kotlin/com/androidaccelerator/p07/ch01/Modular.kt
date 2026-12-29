package com.androidaccelerator.p07.ch01

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import kotlinx.serialization.Serializable

// In a real project, each block is a Gradle module of its own.

// ---------- :core:navigation ----------
interface Navigator {
    fun open(key: NavKey)
    fun back()
}

/** What a feature hands to the app: "these are my screens". */
fun interface FeatureEntries {
    fun EntryProviderScope<NavKey>.install(navigator: Navigator)
}

// ---------- :profile:api ----------
@Serializable data class ProfileKey(val userId: String) : NavKey

// ---------- :orders:api ----------
@Serializable data class OrderKey(val orderId: String) : NavKey

// ---------- :profile:impl, knows :orders:api, but not :orders:impl ----------
val profileEntries = FeatureEntries { navigator ->
    entry<ProfileKey> { key ->
        Column {
            Text("Profile of ${key.userId}")
            Button(onClick = { navigator.open(OrderKey("o-1")) }) { Text("Last order") }
        }
    }
}

// ---------- :orders:impl, knows :profile:api, but not :profile:impl ----------
val orderEntries = FeatureEntries { navigator ->
    entry<OrderKey> { key ->
        Column {
            Text("Order ${key.orderId}")
            Button(onClick = { navigator.open(ProfileKey("bo")) }) { Text("Ordered by Bo") }
        }
    }
}

// ---------- :app, the only one that knows everybody ----------
class BackStackNavigator(private val backStack: NavBackStack<NavKey>) : Navigator {
    override fun open(key: NavKey) {
        if (backStack.lastOrNull() != key) backStack.add(key) // a double tap is one tap
    }
    override fun back() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }
}

@Composable
fun ModularApp(features: Set<FeatureEntries>, start: NavKey) {
    val backStack = rememberNavBackStack(start)
    val navigator = remember(backStack) { BackStackNavigator(backStack) }
    NavDisplay(
        backStack = backStack,
        onBack = navigator::back,
        entryProvider = entryProvider {
            features.forEach { feature -> with(feature) { install(navigator) } }
        },
    )
}
