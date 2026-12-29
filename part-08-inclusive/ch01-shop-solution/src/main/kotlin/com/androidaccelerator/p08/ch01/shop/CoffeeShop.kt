package com.androidaccelerator.p08.ch01.shop

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp

@Composable
fun CoffeeShop(state: ShopState, onOpen: (Coffee) -> Unit = {}) {
    Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp), Arrangement.spacedBy(12.dp)) {
        Text("Today's coffee", Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
        state.menu.forEach { CoffeeCard(it, state, onOpen) }
        Text(
            state.message,
            Modifier.testTag("message").semantics { liveRegion = LiveRegionMode.Polite },
            color = Color(0xFF5C5C5C),
        )
    }
}

@Composable
private fun CoffeeCard(coffee: Coffee, state: ShopState, onOpen: (Coffee) -> Unit) {
    val count = state.count(coffee)
    Column(
        Modifier.testTag("card ${coffee.id}").fillMaxWidth().heightIn(min = 96.dp)
            .background(Color(0xFFF5EFE6))
            .clickable(onClickLabel = "open details") { onOpen(coffee) }
            .semantics {
                stateDescription = if (coffee.soldOut) "Sold out" else "$count in the cart"
                customActions = coffee.actions(count, state)
            }
            .padding(12.dp),
    ) {
        Text(coffee.name, style = MaterialTheme.typography.titleMedium)
        Text(coffee.price, Modifier.testTag("price ${coffee.id}"))
        // For eyes and fingers only. TalkBack gets the same three things from the card itself.
        Box(Modifier.clearAndSetSemantics {}) {
            if (coffee.soldOut) Text("Sold out") else Stepper(count, { state.remove(coffee) }, { state.add(coffee) })
        }
    }
}

private fun Coffee.actions(count: Int, state: ShopState) = buildList {
    if (soldOut) return@buildList
    add(CustomAccessibilityAction("Add to cart") { state.add(this@actions); true })
    if (count > 0) add(CustomAccessibilityAction("Remove one") { state.remove(this@actions); true })
}

@Composable
private fun Stepper(count: Int, onLess: () -> Unit, onMore: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        RoundButton("-", onLess)
        Text("$count")
        RoundButton("+", onMore)
    }
}

/** 48 dp to touch, 32 dp to look at. */
@Composable
private fun RoundButton(sign: String, onClick: () -> Unit) {
    Box(Modifier.testTag(sign).size(48.dp).clickable(onClick = onClick), Alignment.Center) {
        Box(Modifier.size(32.dp).background(Color.White), Alignment.Center) { Text(sign) }
    }
}
