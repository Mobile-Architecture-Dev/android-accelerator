package com.androidaccelerator.p13.ch04.previews

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.androidaccelerator.p13.ch04.CinemaTheme
import com.androidaccelerator.p13.ch04.TicketCard
import com.androidaccelerator.p13.ch04.sampleTicket

/** One annotation, three pictures. */
@Preview(name = "Light")
@Preview(name = "Dark", uiMode = UI_MODE_NIGHT_YES)
@Preview(name = "Big text", fontScale = 2f)
annotation class TicketPreviews

@PreviewTest
@TicketPreviews
@Composable
fun TicketCardPreview() = CinemaTheme { TicketCard(sampleTicket, onBuy = {}) }
