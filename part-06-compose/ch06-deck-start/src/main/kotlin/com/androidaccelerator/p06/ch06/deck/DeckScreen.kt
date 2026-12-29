package com.androidaccelerator.p06.ch06.deck

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

@Composable
fun DeckScreen(pizzas: List<Pizza>, onSwiped: (Pizza, Side) -> Unit) {
    var top by rememberSaveable { mutableIntStateOf(0) }
    var open by rememberSaveable { mutableStateOf<String?>(null) }

    // TODO 3: today, the details appear in one frame. Let the color grow from the card to the details:
    //  SharedTransitionLayout, AnimatedContent, and sharedElement on both color boxes
    Column(Modifier.systemBarsPadding().padding(16.dp)) {
        val pizza = pizzas.find { it.name == open }
        if (pizza == null) {
            CardStack {
                pizzas.drop(top).take(3).forEachIndexed { depth, card ->
                    key(card.name) {
                        val face = @Composable { PizzaCard(card, onClick = { open = card.name }) }
                        if (depth == 0) SwipeCard(onSwiped = { onSwiped(card, it); top++ }) { face() } else face()
                    }
                }
            }
        } else {
            Column(Modifier.clickable { open = null }) {
                Box(Modifier.testTag("details color").fillMaxWidth().height(300.dp).background(pizza.color))
                Text(pizza.text)
            }
        }
    }
}

@Composable
private fun PizzaCard(pizza: Pizza, onClick: () -> Unit) {
    Column(Modifier.testTag(pizza.name).size(240.dp, 320.dp).background(Color.White).clickable(onClick = onClick)) {
        Box(Modifier.testTag("${pizza.name} color").fillMaxWidth().height(200.dp).background(pizza.color))
        Text(pizza.name, Modifier.padding(16.dp))
    }
}
