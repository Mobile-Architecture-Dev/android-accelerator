@file:OptIn(ExperimentalMaterial3AdaptiveApi::class)

package com.androidaccelerator.p07.ch04

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import kotlinx.serialization.Serializable

@Serializable data object RecipeListKey : NavKey
@Serializable data class RecipeKey(val id: Int) : NavKey

enum class Area { Recipes, Shopping }

/** A bar at the bottom of a phone, a rail at the side of everything that's wider. */
@Composable
fun RecipeApp() {
    var area by rememberSaveable { mutableStateOf(Area.Recipes) }
    NavigationSuiteScaffold(
        navigationSuiteItems = {
            for (it in Area.entries) {
                item(selected = it == area, onClick = { area = it }, icon = {}, label = { Text(it.name) })
            }
        },
    ) {
        when (area) {
            Area.Recipes -> Recipes()
            Area.Shopping -> Text("Buy eggs")
        }
    }
}

@Composable
private fun Recipes() {
    val backStack = rememberNavBackStack(RecipeListKey)
    NavDisplay(
        backStack = backStack,
        sceneStrategies = listOf(rememberListDetailSceneStrategy()), // one pane or two?
        entryProvider = entryProvider {
            entry<RecipeListKey>(
                metadata = ListDetailSceneStrategy.listPane(detailPlaceholder = { Text("Hungry?") }),
            ) {
                RecipeList(onOpen = backStack::showRecipe)
            }
            entry<RecipeKey>(metadata = ListDetailSceneStrategy.detailPane()) { RecipeText(it.id) }
        },
    )
}

/** At most one recipe lies on the stack. So "back" doesn't walk through all of them. */
fun NavBackStack<NavKey>.showRecipe(id: Int) {
    removeAll { it is RecipeKey }
    add(RecipeKey(id))
}

@Composable
private fun RecipeList(onOpen: (Int) -> Unit) {
    Column(Modifier.testTag("list")) {
        for (id in 1..5) Button({ onOpen(id) }) { Text("Recipe $id") }
    }
}

@Composable
private fun RecipeText(id: Int) {
    Box(Modifier.fillMaxSize().testTag("detail"), contentAlignment = Alignment.TopCenter) {
        // Lines longer than this are tiring, no matter how big the window is
        Text("How to cook number $id", Modifier.widthIn(max = 640.dp))
    }
}
