package com.androidaccelerator.p06.ch05.tokens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag

/** A warning. The look belongs to the theme, the content to the caller. */
@Composable
fun Banner(
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
    text: @Composable () -> Unit,
) {
    val colors = ShopTheme.colors
    Surface(modifier.testTag("banner").fillMaxWidth(), color = colors.warning, contentColor = colors.onWarning) {
        Column(Modifier.padding(ShopTheme.spaces.medium), Arrangement.spacedBy(ShopTheme.spaces.small)) {
            text()
            action?.invoke()
        }
    }
}
