package com.androidaccelerator.p13.ch01

/** Dummy: only fills a gap. If somebody uses it, that's a mistake. */
val noMail = Mailer { _, _ -> error("Nobody should get mail in this test") }

/** Stub: gives a fixed answer, whatever happens. */
class TenOfEverything : Stock {
    override fun count(flower: String) = 10
    override fun counts(flowers: Set<String>) = flowers.associateWith { 10 }
    override fun take(flower: String, pieces: Int) = Unit
}

/** Fake: really works, only smaller. It remembers what was taken. */
class FakeStock(vararg flowers: Pair<String, Int>) : Stock {
    private val shelf = mutableMapOf(*flowers)
    override fun count(flower: String) = shelf[flower] ?: 0
    override fun counts(flowers: Set<String>) = flowers.associateWith(::count)
    override fun take(flower: String, pieces: Int) {
        check(count(flower) >= pieces) { "Only ${count(flower)} x $flower" }
        shelf[flower] = count(flower) - pieces
    }
}

/** Fake with a notebook. The test looks into it afterwards. */
class FakeMailer : Mailer {
    val sent = mutableListOf<Pair<String, String>>()
    override fun send(to: String, text: String) { sent += to to text }
}
