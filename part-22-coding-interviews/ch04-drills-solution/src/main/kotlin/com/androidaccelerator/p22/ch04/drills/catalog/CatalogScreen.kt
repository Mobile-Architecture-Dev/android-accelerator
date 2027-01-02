package com.androidaccelerator.p22.ch04.drills.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.filter

@Composable
fun CatalogScreen(state: CatalogState, onQuery: (String) -> Unit, onOnlyInStock: (Boolean) -> Unit, onEndReached: () -> Unit, onRetry: () -> Unit) {
    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 16.dp)) {
        OutlinedTextField(state.query, onQuery, Modifier.fillMaxWidth(), label = { Text("Search") }, singleLine = true)
        Row(
            Modifier.fillMaxWidth().toggleable(state.onlyInStock, role = Role.Switch, onValueChange = onOnlyInStock).padding(vertical = 8.dp),
            Arrangement.SpaceBetween, Alignment.CenterVertically,
        ) {
            Text("Only in stock")
            Switch(state.onlyInStock, onCheckedChange = null) // the whole row is the switch
        }
        when (val results = state.results) {
            Results.Loading -> Wheel("Loading products")
            Results.Empty -> Text("Nothing found for \"${state.query}\"")
            Results.Failed -> Problem("No connection", onRetry)
            is Results.Content -> Products(results, onEndReached, onRetry)
        }
    }
}

@Composable
private fun Products(content: Results.Content, onEndReached: () -> Unit, onRetry: () -> Unit) {
    val list = rememberLazyListState()
    val endReached by rememberUpdatedState(onEndReached)
    LaunchedEffect(list, content.products.size) {
        snapshotFlow { list.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0 }
            .filter { it >= content.products.size - 5 } // a little earlier, so that nobody has to wait
            .collect { endReached() }
    }
    LazyColumn(state = list) {
        items(content.products, key = { it.id }) { product ->
            ListItem(
                supportingContent = { Text(if (product.inStock) "In stock" else "Sold out") },
                trailingContent = { Text("%d.%02d".format(product.cents / 100, product.cents % 100)) },
            ) { Text(product.name) }
        }
        when (content.tail) {
            Tail.IDLE -> Unit
            Tail.LOADING -> item(key = "tail") { Wheel("Loading more") }
            Tail.FAILED -> item(key = "tail") { Problem("Couldn't load more", onRetry) }
        }
    }
}

@Composable
private fun Wheel(what: String) = CircularProgressIndicator(Modifier.padding(16.dp).semantics { contentDescription = what })

@Composable
private fun Problem(text: String, onRetry: () -> Unit) = Column {
    Text(text)
    Button(onRetry) { Text("Retry") }
}
