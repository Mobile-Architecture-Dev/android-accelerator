package com.androidaccelerator.p06.ch01

import android.content.res.Configuration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider

/** One annotation, three previews. */
@Preview(name = "light", showBackground = true)
@Preview(name = "dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Preview(name = "large font", fontScale = 2f, showBackground = true)
annotation class ThreeWays

class MailCounts : PreviewParameterProvider<Int> {
    override val values = sequenceOf(0, 1, 12_345)
}

@ThreeWays
@Composable
private fun InboxTitlePreview(@PreviewParameter(MailCounts::class) mails: Int) {
    MaterialTheme(if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()) {
        Surface { InboxTitle(mails) }
    }
}
