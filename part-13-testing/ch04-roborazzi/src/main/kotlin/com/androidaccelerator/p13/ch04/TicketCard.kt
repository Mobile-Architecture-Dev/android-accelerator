package com.androidaccelerator.p13.ch04

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

data class Ticket(val film: String, val time: String, val price: String, val soldOut: Boolean = false)

val sampleTicket = Ticket("The Long Way Home", "8:15 PM", "$12")

@Composable
fun TicketCard(ticket: Ticket, onBuy: () -> Unit, modifier: Modifier = Modifier) {
    Card(modifier.padding(16.dp).fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(ticket.film, style = MaterialTheme.typography.titleLarge)
                Text(ticket.time, style = MaterialTheme.typography.bodyMedium)
            }
            Button(onBuy, enabled = !ticket.soldOut) { Text(if (ticket.soldOut) "Sold out" else ticket.price) }
        }
    }
}

@Composable
fun CinemaTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    // Fixed colors. Colors from the wallpaper would make every picture different.
    MaterialTheme(if (dark) darkColorScheme() else lightColorScheme()) { Surface(content = content) }
}

@Preview
@Composable
private fun TicketCardPreview() = CinemaTheme { TicketCard(sampleTicket, onBuy = {}) }
