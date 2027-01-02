package com.androidaccelerator.p22.ch06.gauntlet.pr14

/**
 * PR 14: "Help pages open inside the app, other pages in the browser."
 */
/** Our WebView has a bridge to the app, so only our own pages may open in it. */
fun opensInApp(url: String): Boolean = url.startsWith("https://") && url.contains("help.example.com")
