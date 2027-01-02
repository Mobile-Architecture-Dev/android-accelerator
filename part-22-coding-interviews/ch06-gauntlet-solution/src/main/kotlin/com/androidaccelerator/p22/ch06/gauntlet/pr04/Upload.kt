package com.androidaccelerator.p22.ch06.gauntlet.pr04

import java.io.IOException
/**
 * PR 4: "Shows a message if the upload fails. Catches everything, so that we never crash."
 */
class Upload(private val send: suspend () -> Unit, private val showError: (String) -> Unit) {
    suspend fun run() {
        try {
            send()
        } catch (_: IOException) { // 👈 what we expect. A cancellation goes on, and a bug stays visible
            showError("Upload failed")
        }
    }
}
