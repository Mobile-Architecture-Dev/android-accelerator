package com.androidaccelerator.p21.ch03.feed

class FeedEngine : Feed {
    override var state = FeedState()
        private set
    private var fresh: Page? = null

    override fun onFirstPage(page: Page) {
        val known = state.posts.mapTo(mutableSetOf()) { it.id }
        if (known.isEmpty()) return replaceWith(page)
        val changed = page.posts.filter { it.id in known }.associateBy { it.id }
        fresh = page
        state = state.copy(
            posts = state.posts.map { changed[it.id] ?: it },
            waiting = page.posts.count { it.id !in known },
        )
    }

    override fun onNextPage(cursor: String, page: Page) {
        if (cursor != state.next) return
        val posts = (state.posts + page.posts).distinctBy { it.id }
        state = state.copy(posts = posts, next = page.next, endReached = page.next == null)
    }

    override fun showWaiting() {
        val page = fresh ?: return
        if (state.waiting == 0) return
        val known = state.posts.mapTo(mutableSetOf()) { it.id }
        if (page.posts.none { it.id in known }) return replaceWith(page)
        state = state.copy(posts = (page.posts + state.posts).distinctBy { it.id }, waiting = 0)
        fresh = null
    }

    override fun onChanged(post: Post) {
        state = state.copy(posts = state.posts.map { if (it.id == post.id) post else it })
        fresh = fresh?.let { page -> page.copy(posts = page.posts.map { if (it.id == post.id) post else it }) }
    }

    private fun replaceWith(page: Page) {
        state = FeedState(page.posts, next = page.next, endReached = page.next == null)
        fresh = null
    }
}
