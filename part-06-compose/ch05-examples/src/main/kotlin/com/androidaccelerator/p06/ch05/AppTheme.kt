package com.androidaccelerator.p06.ch05

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

// Tokens: names with a meaning. Material doesn't have these two.
@Immutable
data class StatusColors(val success: Color, val onSuccess: Color)

private val LightStatus = StatusColors(success = Color(0xFF146C2E), onSuccess = Color.White)
private val DarkStatus = StatusColors(success = Color(0xFF80DA88), onSuccess = Color(0xFF00390F))

private val LocalStatusColors = staticCompositionLocalOf<StatusColors> { error("Wrap your content in AppTheme") }

object AppTheme {
    val status: StatusColors
        @Composable get() = LocalStatusColors.current
}

@Composable
fun AppTheme(
    dark: Boolean = isSystemInDarkTheme(),
    dynamic: Boolean = false,                    // colors from the user's wallpaper
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colors = when {
        dynamic && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        dark -> darkColorScheme(primary = Color(0xFFD0BCFF))
        else -> lightColorScheme(primary = Color(0xFF6D28D9))
    }
    CompositionLocalProvider(LocalStatusColors provides if (dark) DarkStatus else LightStatus) {
        MaterialTheme(colorScheme = colors, content = content)
    }
}

@Composable
fun StatusDemo() {
    Column(Modifier.padding(32.dp)) {
        Surface(color = MaterialTheme.colorScheme.primary) { Text("primary") }
        Surface(color = AppTheme.status.success, contentColor = AppTheme.status.onSuccess) { Text("Paid") }
    }
}
