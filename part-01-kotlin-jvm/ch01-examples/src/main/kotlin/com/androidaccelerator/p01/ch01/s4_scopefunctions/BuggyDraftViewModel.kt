package com.androidaccelerator.p01.ch01.s4_scopefunctions

/** ❌ `?.let { } ?: other()` runs both sides when the block returns null. */
class BuggyDraftViewModel(
    private val drafts: DraftStore,
    private val uploader: Uploader,
) {
    var screen: String = "editing"
        private set

    fun submit() {
        drafts.current()?.let { draft ->
            screen = "uploading"
            uploader.upload(draft)          // returns the receipt id, or null if queued offline
        } ?: showEmpty()
    }

    private fun showEmpty() { screen = "empty" }
}
