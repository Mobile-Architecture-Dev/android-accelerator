package com.androidaccelerator.p06.ch01

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

/** The same input always gives the same picture. */
@Composable
fun InboxTitle(mails: Int, modifier: Modifier = Modifier) {
    val text = when (mails) {
        0 -> "All done"
        1 -> "1 new mail"
        else -> "$mails new mails"
    }
    Text(text, modifier)
}

@Composable
fun InboxScreen(mails: Int, onRefresh: () -> Unit) {
    Scaffold(
        bottomBar = { Button(onRefresh, Modifier.fillMaxWidth().padding(16.dp)) { Text("Refresh") } },
    ) { innerPadding ->                       // so much is covered by the bars
        Column(Modifier.padding(innerPadding).padding(16.dp)) {
            InboxTitle(mails)
        }
    }
}

/** weight() shares what's left over, after the others have been measured. */
@Composable
fun MailRow(sender: String, time: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(sender, Modifier.weight(1f).testTag("sender"))
        Spacer(Modifier.width(8.dp))
        Text(time, Modifier.testTag("time"))
    }
}

@Composable
fun LoadingBox(loading: Boolean, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        content()
        if (loading) CircularProgressIndicator()          // the last one is on top
    }
}

@Composable
fun Spread() {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("A", Modifier.testTag("a"))
        Text("B", Modifier.testTag("b"))
    }
}
