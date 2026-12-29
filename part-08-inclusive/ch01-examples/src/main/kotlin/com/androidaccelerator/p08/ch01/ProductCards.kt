package com.androidaccelerator.p08.ch01

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp

data class Product(val name: String, val price: String, val favorite: Boolean = false)

/** Four stops for one product: name, price, a "black heart suit", and a button that doesn't say what it adds. */
@Composable
fun ChattyCard(product: Product, onAdd: () -> Unit, onFavorite: () -> Unit) {
    Column {
        Text(product.name)
        Text(product.price)
        Text(if (product.favorite) "♥" else "♡", Modifier.clickable(onClick = onFavorite))
        Button(onClick = onAdd) { Text("Add") }
    }
}

/** One stop. Everything you can tap is also an action in the TalkBack menu. */
@Composable
fun CalmCard(product: Product, onOpen: () -> Unit, onAdd: () -> Unit, onFavorite: () -> Unit) {
    Column(
        Modifier
            .clickable(onClickLabel = "open details", onClick = onOpen) // 👈 clickable merges its children
            .semantics {
                stateDescription = if (product.favorite) "Favorite" else "Not a favorite"
                customActions = listOf(
                    CustomAccessibilityAction("Add to cart") { onAdd(); true },
                    CustomAccessibilityAction(if (product.favorite) "Remove favorite" else "Add favorite") { onFavorite(); true },
                )
            },
    ) {
        Text(product.name)
        Text(product.price)
        Row(Modifier.clearAndSetSemantics {}) { // 👈 still there for fingers, gone for TalkBack
            Text(if (product.favorite) "♥" else "♡", Modifier.clickable(onClick = onFavorite).padding(16.dp))
            Button(onClick = onAdd) { Text("Add") }
        }
    }
}
