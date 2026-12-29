package com.androidaccelerator.p06.ch05.tokens

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class ShopColors(val warning: Color, val onWarning: Color)

@Immutable
data class ShopSpaces(val small: Dp = 8.dp, val medium: Dp = 16.dp, val large: Dp = 24.dp)

private val Light = ShopColors(warning = Color(0xFF9A4600), onWarning = Color.White)
private val Dark = ShopColors(warning = Color(0xFFFFB787), onWarning = Color(0xFF4F2100))

private val LocalColors = staticCompositionLocalOf<ShopColors> { error("ShopTheme is missing") }
private val LocalSpaces = staticCompositionLocalOf<ShopSpaces> { error("ShopTheme is missing") }

object ShopTheme {
    val colors: ShopColors @Composable get() = LocalColors.current
    val spaces: ShopSpaces @Composable get() = LocalSpaces.current
}

@Composable
fun ShopTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalColors provides if (dark) Dark else Light, LocalSpaces provides ShopSpaces()) {
        MaterialTheme(if (dark) darkColorScheme() else lightColorScheme()) { Surface(content = content) }
    }
}
