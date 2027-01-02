package com.androidaccelerator.p21.ch03.feed

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FeedEngineTest {
    private val feed: Feed = FeedEngine()
    private fun page(vararg ids: String, next: String? = "more") = Page(ids.map { Post(it) }, next)
    private fun ids() = feed.state.posts.map { it.id }

    @Test fun `the first page is shown at once`() {
        feed.onFirstPage(page("c", "b", "a"))
        assertEquals(listOf("c", "b", "a"), ids())
    }

    @Test fun `new posts wait, and nothing jumps`() {
        feed.onFirstPage(page("c", "b", "a"))
        feed.onFirstPage(page("e", "d", "c"))
        assertEquals(listOf("c", "b", "a"), ids())
        assertEquals(2, feed.state.waiting)
    }

    @Test fun `a tap on the pill puts them on top, without doubles`() {
        feed.onFirstPage(page("c", "b", "a", next = "after-a"))
        feed.onFirstPage(page("e", "d", "c", next = "after-c"))
        feed.showWaiting()
        assertEquals(listOf("e", "d", "c", "b", "a"), ids())
        assertEquals(0, feed.state.waiting)
        assertEquals("after-a", feed.state.next)
    }

    @Test fun `if there is a gap, the old list goes`() {
        feed.onFirstPage(page("c", "b", "a", next = "after-a"))
        feed.onFirstPage(page("z", "y", "x", next = "after-x"))
        feed.showWaiting()
        assertEquals(listOf("z", "y", "x"), ids())
        assertEquals("after-x", feed.state.next)
    }

    @Test fun `a post that moved down in the ranking does not come twice`() {
        feed.onFirstPage(page("c", "b", next = "1"))
        feed.onNextPage("1", page("b", "a", next = "2"))
        assertEquals(listOf("c", "b", "a"), ids())
    }

    @Test fun `the same page twice changes nothing`() {
        feed.onFirstPage(page("c", next = "1"))
        feed.onNextPage("1", page("b", next = "2"))
        feed.onNextPage("1", page("x", next = "9"))
        assertEquals(listOf("c", "b"), ids())
        assertEquals("2", feed.state.next)
    }

    @Test fun `the end is the end`() {
        feed.onFirstPage(page("b", next = "1"))
        feed.onNextPage("1", page("a", next = null))
        assertTrue(feed.state.endReached)
    }

    @Test fun `a new like appears without waiting`() {
        feed.onFirstPage(page("b", "a"))
        feed.onFirstPage(Page(listOf(Post("c"), Post("b", likes = 7)), "more"))
        assertEquals(7, feed.state.posts.first().likes)
    }

    @Test fun `a change reaches the posts that are still waiting, too`() {
        feed.onFirstPage(page("a"))
        feed.onFirstPage(page("b", "a"))
        feed.onChanged(Post("b", likes = 3))
        feed.showWaiting()
        assertEquals(listOf(3, 0), feed.state.posts.map { it.likes })
    }
}
