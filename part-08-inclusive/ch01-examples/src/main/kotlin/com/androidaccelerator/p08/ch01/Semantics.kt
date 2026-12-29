package com.androidaccelerator.p08.ch01

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/** Two stops: "4.8", and then "212 reviews". */
@Composable
fun RatingApart() = Row { Text("4.8"); Text("212 reviews") }

/** One stop. The texts stay as they are and are read one after the other. */
@Composable
fun RatingMerged() = Row(Modifier.semantics(mergeDescendants = true) {}) { Text("4.8"); Text("212 reviews") }

/** One stop, with a sentence of our own. What the children say is thrown away. */
@Composable
fun RatingRewritten() = Row(
    Modifier.clearAndSetSemantics { contentDescription = "Rated 4.8 out of 5, 212 reviews" },
) { Text("4.8"); Text("212 reviews") }

/** The row is the switch: one stop, one large target. The Switch itself only paints. */
@Composable
fun SettingRow(label: String, on: Boolean, onChange: (Boolean) -> Unit) = Row(
    Modifier.fillMaxWidth().toggleable(value = on, role = Role.Switch, onValueChange = onChange).padding(16.dp),
) {
    Text(label, Modifier.weight(1f))
    Switch(checked = on, onCheckedChange = null) // 👈 null: no second stop
}

@Composable
fun SectionTitle(text: String) = Text(text, Modifier.semantics { heading() })

/** Without the groups, TalkBack reads from left to right: right through the middle of both columns. */
@Composable
fun TwoColumns(grouped: Boolean) = Row {
    Column(Modifier.weight(1f).semantics { isTraversalGroup = grouped }) { Text("Pay now"); Text("10 percent off") }
    Column(Modifier.weight(1f).semantics { isTraversalGroup = grouped }) { Text("Pay later"); Text("Full price") }
}

/** Speaks when the text changes, without taking the focus away. */
@Composable
fun CartMessage(message: String) = Text(message, Modifier.semantics { liveRegion = LiveRegionMode.Polite })

@Composable
fun EmailError(message: String?) = Text(
    message ?: "Email",
    Modifier.semantics { if (message != null) error(message) },
)
