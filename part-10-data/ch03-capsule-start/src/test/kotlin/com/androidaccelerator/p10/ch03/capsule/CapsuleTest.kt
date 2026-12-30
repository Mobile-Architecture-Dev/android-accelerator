package com.androidaccelerator.p10.ch03.capsule

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class CapsuleTest {
    private fun parse(vararg cards: String) = FeedParser().parse("""{"cards":[${cards.joinToString()}]}""")
    private val rain = """{"type":"song","id":"s1","title":"Rain","mood":"calm"}"""

    @Test fun `1 today's answer`() = assertEquals(
        Feed(listOf(SongCard("s1", "Rain", Mood.CALM), ConcertCard("c1", "Oslo", 12)), 0),
        parse(rain, """{"type":"concert","id":"c1","city":"Oslo","seats_left":12}"""),
    )

    @Test fun `2 new fields don't bother anyone`() = assertEquals(1,
        FeedParser().parse("""{"version":9,"cards":[{"type":"song","id":"s1","title":"Rain","mood":"calm","bpm":80}]}""").cards.size)

    @Test fun `3 an unknown type becomes a card with a text`() = assertEquals(
        listOf(UnknownCard("h1", "A hologram. Please update.")),
        parse("""{"type":"hologram","id":"h1","fallback_text":"A hologram. Please update.","depth":3}""").cards)

    @Test fun `4 an unknown mood isn't an accident`() =
        assertEquals(Mood.UNKNOWN, (parse("""{"type":"song","id":"s1","title":"Rain","mood":"nostalgic"}""").cards.single() as SongCard).mood)

    @Test fun `5 missing and null are both allowed, where that makes sense`() {
        val cards = parse("""{"type":"concert","id":"c1","city":"Oslo"}""", """{"type":"concert","id":"c2","city":"Rome","seats_left":null}""", """{"type":"song","id":"s2","title":"Sun","mood":null}""").cards
        assertEquals(listOf(ConcertCard("c1", "Oslo", null), ConcertCard("c2", "Rome", null), SongCard("s2", "Sun", Mood.UNKNOWN)), cards)
    }

    @Test fun `6 one broken card doesn't take the others with it`() =
        assertEquals(Feed(listOf(SongCard("s1", "Rain", Mood.CALM)), dropped = 3), parse("""{"type":"song","id":"s9"}""", rain, "42", """{"type":["song"],"id":"s8"}"""))

    @Test fun `7 but nonsense stays nonsense`() { assertFailsWith<IllegalArgumentException> { FeedParser().parse("<html>Wi-Fi login</html>") } }

    @Test fun `8 an empty evening`() = assertEquals(Feed(emptyList(), 0), FeedParser().parse("{}"))
}
