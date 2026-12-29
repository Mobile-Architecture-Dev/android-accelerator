package com.androidaccelerator.p07.ch01

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navigation
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable

// The routes: what used to be strings like "pizza/{id}?size={size}"
@Serializable data object Menu
@Serializable data class Pizza(val id: Int, val size: Int = 30)
@Serializable data object Checkout // a nested graph
@Serializable data object Address
@Serializable data object Payment
@Serializable data object Done

@Composable
fun PizzaNavHost(nav: NavHostController = rememberNavController()) {
    NavHost(nav, startDestination = Menu) {
        composable<Menu> { MenuScreen(onOpen = { id -> nav.navigate(Pizza(id)) }) }
        composable<Pizza> { entry ->
            val pizza = entry.toRoute<Pizza>()
            PizzaScreen(pizza.id, pizza.size, onOrder = { nav.navigate(Checkout) })
        }
        navigation<Checkout>(startDestination = Address) {
            composable<Address> { entry ->
                AddressScreen(checkoutViewModel(nav, entry), onNext = { nav.navigate(Payment) })
            }
            composable<Payment> { entry ->
                PaymentScreen(checkoutViewModel(nav, entry), onPaid = { nav.finishCheckout() })
            }
        }
        composable<Done> { Text("Your pizza is on its way") }
    }
}

/** One ViewModel for the whole checkout: it belongs to the graph, not to a screen. */
@Composable
private fun checkoutViewModel(nav: NavController, entry: NavBackStackEntry): CheckoutViewModel {
    val graph = remember(entry) { nav.getBackStackEntry<Checkout>() }
    return viewModel(graph)
}

fun NavController.finishCheckout() = navigate(Done) {
    popUpTo<Menu>() // remove everything above the menu
    launchSingleTop = true // two taps on "Pay" are one
}

class CheckoutViewModel : ViewModel() {
    var street by mutableStateOf("")
    override fun onCleared() { log += "checkout cleared" }
    companion object { val log = mutableListOf<String>() }
}

/** A ViewModel finds the arguments of its screen in the SavedStateHandle. */
class PizzaViewModel(handle: SavedStateHandle) : ViewModel() {
    val pizza = handle.toRoute<Pizza>()
}

@Composable
fun MenuScreen(onOpen: (Int) -> Unit) {
    Column {
        Text("Menu")
        for (id in 1..3) Button(onClick = { onOpen(id) }) { Text("Open pizza $id") }
    }
}

@Composable
fun PizzaScreen(id: Int, size: Int, onOrder: () -> Unit) {
    Column {
        Text("Pizza $id, $size cm")
        Button(onClick = onOrder) { Text("Order") }
    }
}

@Composable
private fun AddressScreen(checkout: CheckoutViewModel, onNext: () -> Unit) {
    Button(onClick = { checkout.street = "Baker Street 221b"; onNext() }) { Text("Deliver to Baker Street") }
}

@Composable
private fun PaymentScreen(checkout: CheckoutViewModel, onPaid: () -> Unit) {
    Column {
        Text("To: ${checkout.street}")
        Button(onClick = onPaid) { Text("Pay") }
    }
}
