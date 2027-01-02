package com.androidaccelerator.p21.ch08

import kotlin.test.Test
import kotlin.test.assertEquals

class NotesTest {
    private fun typed(phone: String, word: String): Pair<SharedText, List<Op>> {
        val text = SharedText(phone)
        return text to word.mapIndexed { i, c -> text.type(i, c) }
    }

    @Test fun `two people type at the same time, and both see the same`() {
        val (ana, start) = typed("ana", "tea")
        val bo = SharedText("bo").apply { start.forEach(::apply) }
        val fromAna = "hot ".mapIndexed { i, c -> ana.type(i, c) }
        val fromBo = " now".mapIndexed { i, c -> bo.type(3 + i, c) }
        fromBo.forEach(ana::apply)
        fromAna.forEach(bo::apply)
        assertEquals("hot tea now", ana.text)
        assertEquals(ana.text, bo.text)
    }

    @Test fun `at the same place, it's still the same for both`() {
        val (ana, start) = typed("ana", "ab")
        val bo = SharedText("bo").apply { start.forEach(::apply) }
        val one = ana.type(1, 'X')
        val two = bo.type(1, 'Y')
        ana.apply(two)
        bo.apply(one)
        assertEquals(ana.text, bo.text)
    }

    @Test fun `one deletes the letter that the other one writes after`() {
        val (ana, start) = typed("ana", "abc")
        val bo = SharedText("bo").apply { start.forEach(::apply) }
        val delete = ana.erase(1)
        val insert = bo.type(2, 'X')
        ana.apply(insert)
        bo.apply(delete)
        assertEquals("aXc", ana.text)
        assertEquals("aXc", bo.text)
    }

    @Test fun `a thousand random changes on three phones end in one text`() {
        val random = kotlin.random.Random(21)
        val phones = listOf("a", "b", "c").map(::SharedText)
        repeat(50) {
            val ops = phones.flatMap { phone ->
                List(7) {
                    val length = phone.text.length
                    if (length > 3 && random.nextInt(4) == 0) phone.erase(random.nextInt(length))
                    else phone.type(random.nextInt(length + 1), 'a' + random.nextInt(26))
                }
            }
            phones.forEach { phone -> ops.forEach(phone::apply) }
            assertEquals(1, phones.map { it.text }.toSet().size)
        }
    }

    @Test fun `what's deleted still takes up space`() {
        val (ana, _) = typed("ana", "hello")
        repeat(5) { ana.erase(0) }
        assertEquals("", ana.text)
        assertEquals(5, ana.stored)
    }

    @Test fun `different paragraphs never meet, and the same one asks`() {
        val base = Block("p1", "Buy milk", 3)
        assertEquals(Merge.Done(Block("p1", "Buy tea", 3)), merge(base, "Buy tea", base))
        assertEquals(Merge.Done(Block("p1", "Buy bread", 4)), merge(base, "Buy milk", Block("p1", "Buy bread", 4)))
        assertEquals(Merge.KeepBoth(Block("p1", "Buy bread", 4), "Buy tea"), merge(base, "Buy tea", Block("p1", "Buy bread", 4)))
    }
}
