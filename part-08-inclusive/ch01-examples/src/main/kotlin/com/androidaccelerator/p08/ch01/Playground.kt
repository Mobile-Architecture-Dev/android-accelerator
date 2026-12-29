package com.androidaccelerator.p08.ch01

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

/** Turn on TalkBack and swipe through. Count the stops in the first and the second card. */
@Composable
fun Playground() {
    var favorite by remember { mutableStateOf(false) }
    var inCart by remember { mutableIntStateOf(0) }
    var dark by remember { mutableStateOf(false) }
    val mug = Product("Blue mug", "$12", favorite)
    Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp), Arrangement.spacedBy(24.dp)) {
        SectionTitle("Chatty")
        ChattyCard(mug, onAdd = { inCart++ }, onFavorite = { favorite = !favorite })
        SectionTitle("Calm")
        CalmCard(mug, onOpen = {}, onAdd = { inCart++ }, onFavorite = { favorite = !favorite })
        CartMessage("$inCart in the cart")
        SectionTitle("Rating")
        RatingApart(); RatingMerged(); RatingRewritten()
        SettingRow("Dark theme", dark) { dark = it }
        TwoColumns(grouped = false); TwoColumns(grouped = true)
        AndroidView(::StarsView, Modifier.size(240.dp, 48.dp))
    }
}
