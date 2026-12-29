package com.androidaccelerator.p06.ch02

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch

@Composable
fun ScrollToTopList() {
    val list = rememberLazyListState()
    val scope = rememberCoroutineScope()
    // The offset changes in each frame. The answer changes once.
    val showButton by remember { computedStateOf { list.firstVisibleItemIndex > 0 } }
    Box {
        LazyColumn(state = list) { items(100) { Text("Row $it") } }
        if (showButton) Button(onClick = { scope.launch { list.animateScrollToItem(0) } }) { Text("To the top") }
    }
}
