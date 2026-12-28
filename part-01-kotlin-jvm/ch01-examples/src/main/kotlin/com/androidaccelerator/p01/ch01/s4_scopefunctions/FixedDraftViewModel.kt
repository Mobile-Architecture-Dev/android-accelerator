package com.androidaccelerator.p01.ch01.s4_scopefunctions

/** ✅ A plain `if` for two actions. */
class FixedDraftViewModel(
    private val drafts: DraftStore,
    private val uploader: Uploader,
) {
    var screen: String = "editing"
        private set

    fun submit() {
        val draft = drafts.current()
        if (draft == null) {
            showEmpty()
            return
        }
        screen = "uploading"
        uploader.upload(draft)
    }

    private fun showEmpty() { screen = "empty" }
}
