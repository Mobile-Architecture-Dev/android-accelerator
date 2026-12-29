package com.androidaccelerator.p08.ch02

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

@Composable
fun Postcards() = Column(Modifier.padding(16.dp), Arrangement.spacedBy(12.dp)) {
    val res = LocalResources.current
    for (n in listOf(1, 3, 5, 22)) Text(pluralStringResource(R.plurals.letters, n, n))
    Text(res.shared("female", 3))
    Text(res.call("+48 22 555 01 23"))
    NextButton()
    PlayerControls()
    Row {
        listOf("English" to "en-US", "Polski" to "pl", "العربية" to "ar", "Phone" to null).forEach { (name, tag) ->
            TextButton(onClick = { useLanguage(tag) }) { Text(name) }
        }
    }
}

/** The arrow points to where it goes on. In Arabic, that's to the left. */
@Composable
fun NextButton() = Row(Modifier.padding(start = 16.dp), verticalAlignment = Alignment.CenterVertically) {
    Text(stringResource(R.string.next))
    Image(painterResource(R.drawable.ic_next), contentDescription = null)
}

/** "Play" points in the direction of the tape, not of the text: it's the same in every language. */
@Composable
fun PlayerControls() = CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
    Row(Modifier.padding(16.dp), Arrangement.spacedBy(24.dp)) { Text("⏮"); Text("▶"); Text("⏭") }
}
