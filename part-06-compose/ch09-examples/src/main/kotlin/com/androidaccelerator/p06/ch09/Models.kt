package com.androidaccelerator.p06.ch09

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.NonSkippableComposable
import androidx.compose.runtime.SideEffect
import kotlinx.collections.immutable.ImmutableList
import java.time.LocalDate
import java.time.LocalTime

data class Flat(val id: Int, val name: String)                    // stable
data class WithVar(var name: String)                              // unstable: can change in secret
data class WithList(val tags: List<String>)                       // unknown: List is an interface
@Immutable data class Promised(val tags: List<String>)            // stable, because you've said so
data class WithDate(val day: LocalDate)                           // stable, because of stability.conf
data class WithTime(val time: LocalTime)                          // unstable: not in the file

val ran = mutableListOf<String>()

@Composable fun FlatRow(flat: Flat) { SideEffect { ran += "flat" }; Text(flat.name) }
@Composable fun VarRow(item: WithVar) { SideEffect { ran += "var" }; Text(item.name) }
@Composable fun ListRow(item: WithList) { SideEffect { ran += "list" }; Text("${item.tags}") }
@Composable fun PromisedRow(item: Promised) { SideEffect { ran += "promised" }; Text("${item.tags}") }
@Composable fun DateRow(item: WithDate) { SideEffect { ran += "date" }; Text("${item.day}") }
@Composable fun TimeRow(item: WithTime) { SideEffect { ran += "time" }; Text("${item.time}") }
@Composable fun Tags(tags: List<String>) { SideEffect { ran += "tags" }; Text("$tags") }
@Composable fun ImmutableTags(tags: ImmutableList<String>) { SideEffect { ran += "immutable" }; Text("$tags") }

@NonSkippableComposable
@Composable fun Always(flat: Flat) { SideEffect { ran += "always" }; Text(flat.name) }

@Composable fun Tap(onTap: () -> Unit) { SideEffect { ran += "tap" }; Text("tap $onTap".take(3)) }
