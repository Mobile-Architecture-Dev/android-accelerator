@file:OptIn(ExperimentalMaterial3AdaptiveApi::class)

package com.androidaccelerator.p07.ch04.mail

import androidx.compose.foundation.focusable
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.PaneScaffoldDirective
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.window.core.layout.WindowSizeClass.Companion.HEIGHT_DP_MEDIUM_LOWER_BOUND

@Composable
fun LettersApp() {
    var area by rememberSaveable { mutableStateOf(Area.Letters) }
    NavigationSuiteScaffold(
        navigationSuiteItems = {
            for (it in Area.entries) {
                item(selected = it == area, onClick = { area = it }, icon = {}, label = { Text(it.name) })
            }
        },
    ) {
        when (area) {
            Area.Letters -> Letters()
            Area.Stamps -> Text("Your stamps")
        }
    }
}

@Composable
private fun Letters() {
    val backStack = rememberNavBackStack(LetterListKey)
    val openLetter = (backStack.lastOrNull() as? LetterKey)?.id
    val focus = remember { FocusRequester() }
    fun open(id: Int) {
        backStack.showLetter(id)
        focus.requestFocus() // after a tap, nobody has the focus. Then the arrow keys would go nowhere
    }

    NavDisplay(
        backStack = backStack,
        modifier = Modifier.arrowKeys(openLetter, onOpen = ::open).focusRequester(focus).focusable(),
        sceneStrategies = listOf(rememberListDetailSceneStrategy(directive = letterDirective())),
        entryProvider = entryProvider {
            entry<LetterListKey>(
                metadata = ListDetailSceneStrategy.listPane(detailPlaceholder = { Text("Pick a letter") }),
            ) {
                LetterList(selected = openLetter, onOpen = ::open)
            }
            entry<LetterKey>(metadata = ListDetailSceneStrategy.detailPane()) { LetterText(it.id) }
        },
    )
}

/** Two panes next to each other need width, but also some height. A phone on its side has none. */
@Composable
private fun letterDirective(): PaneScaffoldDirective {
    val window = currentWindowAdaptiveInfoV2()
    val directive = calculatePaneScaffoldDirective(window)
    val tallEnough = window.windowSizeClass.isHeightAtLeastBreakpoint(HEIGHT_DP_MEDIUM_LOWER_BOUND)
    return if (tallEnough) directive else directive.copy(maxHorizontalPartitions = 1)
}

/** Exchanges the open letter, instead of putting another one on top. */
private fun NavBackStack<NavKey>.showLetter(id: Int) {
    removeAll { it is LetterKey }
    add(LetterKey(id))
}

private fun Modifier.arrowKeys(open: Int?, onOpen: (Int) -> Unit) = onKeyEvent { event ->
    val step = when (event.key) {
        Key.DirectionDown -> 1
        Key.DirectionUp -> -1
        else -> return@onKeyEvent false
    }
    val next = (open ?: return@onKeyEvent false) + step
    if (next !in 1..LETTERS) return@onKeyEvent false
    if (event.type == KeyEventType.KeyDown) onOpen(next)
    true
}
