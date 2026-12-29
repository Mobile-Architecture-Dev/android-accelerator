package com.androidaccelerator.p06.ch05.tokens

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// TODO: the theme has no place for the colors "warning" and "on warning", and none for spaces.
//  light: warning 0xFF9A4600 with white on it, dark: warning 0xFFFFB787 with 0xFF4F2100 on it
//  spaces: small 8, medium 16, large 24
@Composable
fun ShopTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(if (dark) darkColorScheme() else lightColorScheme()) { Surface(content = content) }
}
