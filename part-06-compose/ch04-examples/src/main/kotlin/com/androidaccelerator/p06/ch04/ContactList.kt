package com.androidaccelerator.p06.ch04

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

data class Contact(val id: Long, val name: String)

val contacts = List(200) { Contact(it.toLong(), "${'A' + it / 10 % 26}-person $it") }

@Composable
fun ContactList(contacts: List<Contact>) {
    val byLetter = remember(contacts) { contacts.groupBy { it.name.first() } }
    LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
        byLetter.forEach { (letter, people) ->
            stickyHeader(key = "header $letter", contentType = "header") {
                Surface(Modifier.fillMaxWidth()) { Text("$letter", Modifier.testTag("header $letter")) }
            }
            items(people, key = { it.id }, contentType = { "contact" }) { person ->
                Text(person.name, Modifier.height(56.dp).animateItem())
            }
        }
    }
}

/** As many columns as fit, with at least 120 dp for each. */
@Composable
fun PhotoGrid(photos: List<String>) {
    LazyVerticalGrid(GridCells.Adaptive(minSize = 120.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        item(span = { GridItemSpan(maxLineSpan) }) { Text("Holiday", Modifier.testTag("title")) }
        items(photos) { Text(it, Modifier.height(120.dp).testTag(it)) }
    }
}
