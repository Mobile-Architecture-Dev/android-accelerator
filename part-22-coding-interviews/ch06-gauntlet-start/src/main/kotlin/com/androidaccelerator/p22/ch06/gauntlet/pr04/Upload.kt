package com.androidaccelerator.p22.ch06.gauntlet.pr04

/**
 * PR 4: "Shows a message if the upload fails. Catches everything, so that we never crash."
 */
class Upload(private val send: suspend () -> Unit, private val showError: (String) -> Unit) {
    suspend fun run() {
        try {
            send()
        } catch (e: Exception) {
            showError("Upload failed")
        }
    }
}
