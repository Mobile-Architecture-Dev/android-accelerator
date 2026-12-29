package com.androidaccelerator.p07.ch04.mail

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay

/** Built for a phone, held upright. */
@Composable
fun LettersApp() {
    var area by rememberSaveable { mutableStateOf(Area.Letters) }
    Scaffold(
        bottomBar = {
            NavigationBar {
                for (it in Area.entries) {
                    NavigationBarItem(selected = it == area, onClick = { area = it }, icon = {}, label = { Text(it.name) })
                }
            }
        },
    ) { padding ->
        when (area) {
            Area.Letters -> Letters(Modifier.padding(padding))
            Area.Stamps -> Text("Your stamps", Modifier.padding(padding))
        }
    }
}

@Composable
private fun Letters(modifier: Modifier) {
    val backStack = rememberNavBackStack(LetterListKey)
    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        entryProvider = entryProvider {
            entry<LetterListKey> { LetterList(selected = null, onOpen = { backStack.add(LetterKey(it)) }) }
            entry<LetterKey> { LetterText(it.id) }
        },
    )
}
