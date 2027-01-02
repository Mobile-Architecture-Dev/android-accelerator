package com.androidaccelerator.p21.ch03.feed

/** Works in the demo. Jumps, doubles, and forgets in real life. Yours to repair. */
class FeedEngine : Feed {
    override var state = FeedState()
        private set

    override fun onFirstPage(page: Page) {
        state = FeedState(page.posts, next = page.next, endReached = page.next == null)
    }

    override fun onNextPage(cursor: String, page: Page) {
        state = state.copy(posts = state.posts + page.posts, next = page.next)
    }

    override fun showWaiting() {
        // TODO
    }

    override fun onChanged(post: Post) {
        // TODO
    }
}
