package com.androidaccelerator.p08.ch01.shop

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

/** Looks fine. Now close your eyes, and order a flat white. */
@Composable
fun CoffeeShop(state: ShopState, onOpen: (Coffee) -> Unit = {}) {
    Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp), Arrangement.spacedBy(12.dp)) {
        Text("Today's coffee", style = MaterialTheme.typography.headlineSmall)
        state.menu.forEach { CoffeeCard(it, state, onOpen) }
        Text(state.message, color = Color(0xFFB5B5B5), modifier = Modifier.testTag("message"))
    }
}

@Composable
private fun CoffeeCard(coffee: Coffee, state: ShopState, onOpen: (Coffee) -> Unit) {
    Column(
        Modifier.testTag("card ${coffee.id}").fillMaxWidth().height(96.dp)
            .alpha(if (coffee.soldOut) 0.4f else 1f)
            .background(Color(0xFFF5EFE6)).padding(12.dp),
    ) {
        Text(coffee.name, Modifier.clickable { onOpen(coffee) }, style = MaterialTheme.typography.titleMedium)
        Text(coffee.price, Modifier.testTag("price ${coffee.id}"))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RoundButton("-") { state.remove(coffee) }
            Text("${state.count(coffee)}")
            RoundButton("+") { state.add(coffee) }
        }
    }
}

@Composable
private fun RoundButton(sign: String, onClick: () -> Unit) {
    Box(Modifier.testTag(sign).size(24.dp).background(Color.White).clickable(onClick = onClick), Alignment.Center) { Text(sign) }
}
