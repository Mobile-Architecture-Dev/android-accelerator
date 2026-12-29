package com.androidaccelerator.p06.ch06.deck

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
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

    SharedTransitionLayout(Modifier.systemBarsPadding().padding(16.dp)) {
        AnimatedContent(pizzas.find { it.name == open }, label = "details") { pizza ->
            if (pizza == null) {
                CardStack {
                    pizzas.drop(top).take(3).forEachIndexed { depth, card ->
                        key(card.name) {
                            val color = Modifier.sharedPizza(card, this@SharedTransitionLayout, this@AnimatedContent)
                            val face = @Composable { PizzaCard(card, color, onClick = { open = card.name }) }
                            if (depth == 0) SwipeCard(onSwiped = { onSwiped(card, it); top++ }) { face() } else face()
                        }
                    }
                }
            } else {
                Column(Modifier.clickable { open = null }) {
                    val color = Modifier.sharedPizza(pizza, this@SharedTransitionLayout, this@AnimatedContent)
                    Box(color.testTag("details color").fillMaxWidth().height(300.dp).background(pizza.color))
                    Text(pizza.text)
                }
            }
        }
    }
}

/** The same key on both sides: that's the whole connection. */
@Composable
private fun Modifier.sharedPizza(pizza: Pizza, shared: SharedTransitionScope, visibility: AnimatedVisibilityScope) =
    with(shared) { sharedElement(rememberSharedContentState(key = pizza.name), visibility) }

@Composable
private fun PizzaCard(pizza: Pizza, colorModifier: Modifier, onClick: () -> Unit) {
    Column(Modifier.testTag(pizza.name).size(240.dp, 320.dp).background(Color.White).clickable(onClick = onClick)) {
        Box(colorModifier.testTag("${pizza.name} color").fillMaxWidth().height(200.dp).background(pizza.color))
        Text(pizza.name, Modifier.padding(16.dp))
    }
}
