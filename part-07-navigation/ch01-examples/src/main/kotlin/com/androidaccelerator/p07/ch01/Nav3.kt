package com.androidaccelerator.p07.ch01

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.runtime.result.LocalResultEventBus
import androidx.navigation3.runtime.result.ResultEffect
import androidx.navigation3.runtime.result.rememberResultEventBusNavEntryDecorator
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.ui.NavDisplay
import kotlinx.serialization.Serializable

@Serializable data object MenuKey : NavKey
@Serializable data class PizzaKey(val id: Int) : NavKey
@Serializable data object ToppingKey : NavKey

@Composable
fun TinyPizzaApp() {
    val backStack = rememberNavBackStack(MenuKey) // a list. That's all
    NavDisplay(
        backStack = backStack,
        entryProvider = entryProvider {
            entry<MenuKey> { MenuScreen(onOpen = { id -> backStack.add(PizzaKey(id)) }) }
            entry<PizzaKey> { key -> Text("Pizza ${key.id}") }
        },
    )
}

@Composable
fun PizzaApp(backStack: NavBackStack<NavKey> = rememberNavBackStack(MenuKey)) {
    NavDisplay(
        backStack = backStack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(), // rememberSaveable per entry
            rememberViewModelStoreNavEntryDecorator(), // ViewModels per entry
            rememberResultEventBusNavEntryDecorator(), // results between entries
        ),
        sceneStrategies = listOf(DialogSceneStrategy()),
        entryProvider = entryProvider {
            entry<MenuKey> { MenuScreen(onOpen = { id -> backStack.add(PizzaKey(id)) }) }
            entry<PizzaKey> { key ->
                PizzaDetails(key.id, onPickTopping = { backStack.add(ToppingKey) })
            }
            entry<ToppingKey>(metadata = DialogSceneStrategy.dialog()) {
                val results = LocalResultEventBus.current
                ToppingPicker(onPicked = {
                    results.sendResult(it)
                    backStack.removeLastOrNull()
                })
            }
        },
    )
}

@Serializable data class Topping(val name: String)

@Composable
fun PizzaDetails(id: Int, onPickTopping: () -> Unit) {
    val viewModel = viewModel { PizzaDetailsViewModel(id) }
    var topping by rememberSaveable { mutableStateOf("nothing") }
    ResultEffect<Topping> { topping = it.name }
    Column {
        Text("Pizza ${viewModel.id} with $topping")
        Button(onClick = onPickTopping) { Text("Pick a topping") }
    }
}

@Composable
fun ToppingPicker(onPicked: (Topping) -> Unit) {
    Column {
        for (name in listOf("Olives", "Pineapple")) {
            Button(onClick = { onPicked(Topping(name)) }) { Text(name) }
        }
    }
}

class PizzaDetailsViewModel(val id: Int) : ViewModel() {
    override fun onCleared() { log += "pizza $id cleared" }
    companion object { val log = mutableListOf<String>() }
}
