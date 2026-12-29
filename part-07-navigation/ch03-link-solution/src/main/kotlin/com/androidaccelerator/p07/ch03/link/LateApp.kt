package com.androidaccelerator.p07.ch03.link

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.serializer

// You don't have to change anything in this file.

/** Pretends to be the account. In a real app, it would come out of an encrypted store. */
class Session(loggedIn: Boolean = false) {
    var isLoggedIn by mutableStateOf(loggedIn)
}

@Composable
fun LateApp(links: Flow<String>, session: Session) {
    val backStack = rememberSerializable(serializer = serializer<NavBackStack<Screen>>()) { NavBackStack(Home) }
    val router = remember(backStack, session) { Router(backStack, session) }
    LaunchedEffect(router) { links.collect(router::openLink) }

    NavDisplay(
        backStack = backStack,
        modifier = Modifier.safeDrawingPadding(),
        onBack = router::back,
        entryProvider = entryProvider {
            entry<Home> {
                Column {
                    Text("Home")
                    Button({ router.open(Dish(1)) }) { Text("Dish of the day") }
                    Button({ router.open(Invoices) }) { Text("My invoices") }
                    if (!session.isLoggedIn) Button({ router.open(Login()) }) { Text("Log in") }
                }
            }
            entry<Dish> { Text("Dish ${it.id}") }
            entry<Order> { Text("Order ${it.id}") }
            entry<Invoices> { Text("Your invoices") }
            entry<Login> {
                Button({ session.isLoggedIn = true; router.loggedIn() }) { Text("It's me") }
            }
        },
    )
}
