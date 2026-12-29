package com.androidaccelerator.p07.ch04.mail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object LetterListKey : NavKey
@Serializable data class LetterKey(val id: Int) : NavKey

enum class Area { Letters, Stamps }

const val LETTERS = 8

@Composable
fun LetterList(selected: Int?, onOpen: (Int) -> Unit) {
    LazyColumn(Modifier.testTag("list")) {
        items(LETTERS) { index ->
            val id = index + 1
            ListItem(selected = id == selected, onClick = { onOpen(id) }) {
                Text("Letter $id")
            }
        }
    }
}

@Composable
fun LetterText(id: Int) {
    var reply by rememberSaveable { mutableStateOf("") }
    Box(Modifier.fillMaxSize().testTag("detail"), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 640.dp)) {
            Text("Dear reader number $id, " + "it has been a long time. ".repeat(20), Modifier.testTag("text"))
            TextField(reply, { reply = it }, Modifier.testTag("reply"), label = { Text("Reply") })
        }
    }
}
