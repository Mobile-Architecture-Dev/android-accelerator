package com.androidaccelerator.p22.ch06.gauntlet.pr14

import java.net.URI
/**
 * PR 14: "Help pages open inside the app, other pages in the browser."
 */
/** Our WebView has a bridge to the app, so only our own pages may open in it. */
fun opensInApp(url: String): Boolean {
    val uri = runCatching { URI(url) }.getOrNull() ?: return false
    return uri.scheme == "https" && uri.host == "help.example.com" // 👈 compare the host, and don't search in the text
}
