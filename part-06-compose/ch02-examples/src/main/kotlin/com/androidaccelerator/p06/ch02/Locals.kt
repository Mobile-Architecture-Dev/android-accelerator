package com.androidaccelerator.p06.ch02

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf

enum class Spacing { Cozy, Compact }

val LocalSpacing = compositionLocalOf { Spacing.Cozy }
val LocalSpacingStatic = staticCompositionLocalOf { Spacing.Cozy }

val runs = mutableListOf<String>()

@Composable
fun DynamicProvider(value: Spacing) =
    CompositionLocalProvider(LocalSpacing provides value) { Middle { Reader(static = false) } }

@Composable
fun StaticProvider(value: Spacing) =
    CompositionLocalProvider(LocalSpacingStatic provides value) { Middle { Reader(static = true) } }

@Composable
private fun Middle(content: @Composable () -> Unit) { runs += "Middle"; content() }

@Composable
private fun Reader(static: Boolean) {
    runs += "Reader"
    Text(if (static) LocalSpacingStatic.current.name else LocalSpacing.current.name)
}
