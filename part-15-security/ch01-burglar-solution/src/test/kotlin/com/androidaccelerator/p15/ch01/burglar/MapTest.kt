package com.androidaccelerator.p15.ch01.burglar

import com.androidaccelerator.p15.ch01.burglar.Stride.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MapTest {
    private val map: BurglarsMap = NightMap()
    private val app = Place("our app", Zone.PHONE_APP, Kind.PROCESS)
    private val db = Place("database", Zone.PHONE_APP, Kind.STORE)
    private val chat = Place("chat app", Zone.OTHER_APPS, Kind.PROCESS)
    private val server = Place("server", Zone.OUR_SERVER, Kind.PROCESS)

    private val link = Flow(chat, app, "payment link")
    private val contacts = Flow(app, db, "contacts", secret = true)
    private val transfer = Flow(app, server, "transfer", secret = true, changesSomething = true)
    private val balance = Flow(server, app, "balance", secret = true)
    private val all = listOf(link, contacts, transfer, balance)

    private fun types(flow: Flow) = map.threats(all).filter { it.flow == flow }.map { it.type }.toSet()

    @Test fun `no border, no burglar`() = assertEquals(emptySet(), types(contacts))

    @Test fun `a link from outside can lie, even if it isn't a secret`() =
        assertEquals(setOf(SPOOFING, TAMPERING), types(link))

    @Test fun `sending money raises all six questions`() =
        assertEquals(Stride.entries.toSet(), types(transfer))

    @Test fun `one answer isn't six answers`() {
        val open = map.open(listOf(transfer), listOf(Defence(TAMPERING, "transfer", Zone.OUR_SERVER, "signature")))
        assertEquals(Stride.entries.toSet() - TAMPERING, open.map { it.type }.toSet())
    }

    @Test fun `the burglar's own guard dog doesn't count`() {
        val inTheApp = Defence(ELEVATION_OF_PRIVILEGE, "transfer", Zone.PHONE_APP, "the button is grey")
        val onTheServer = Defence(ELEVATION_OF_PRIVILEGE, "transfer", Zone.OUR_SERVER, "checks the limit")
        assertTrue(map.open(listOf(transfer), listOf(inTheApp)).any { it.type == ELEVATION_OF_PRIVILEGE })
        assertTrue(map.open(listOf(transfer), listOf(onTheServer)).none { it.type == ELEVATION_OF_PRIVILEGE })
    }

    @Test fun `whoever sends a secret has to wrap it up`() {
        val tls = Defence(INFORMATION_DISCLOSURE, "transfer", Zone.PHONE_APP, "TLS")
        assertTrue(map.open(listOf(transfer), listOf(tls)).none { it.type == INFORMATION_DISCLOSURE })
    }

    @Test fun `the most dangerous one first`() {
        val order = map.open(all, emptyList()).map { it.flow.data }.distinct()
        assertEquals(listOf("transfer", "balance", "payment link"), order)
    }
}
