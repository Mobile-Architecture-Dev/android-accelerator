package com.androidaccelerator.p15.ch05

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebView
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature

/** The same page, with two kinds of bridges. The page contains an advertisement from somewhere else. */
class PageActivity : Activity() {
    val calls = mutableListOf<String>()

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.allowFileAccess = false      // The default since API 30.
        web.settings.allowContentAccess = false   // The default is true!

        // 🐛 The old bridge: every frame can call it.
        web.addJavascriptInterface(object {
            @JavascriptInterface fun hello(who: String) { runOnUiThread { calls += "old: $who" } }
        }, "OldBridge")

        // The new one: only pages from this origin even see it, and we learn who's calling.
        if (WebViewFeature.isFeatureSupported(WebViewFeature.WEB_MESSAGE_LISTENER)) WebViewCompat.addWebMessageListener(web, "newBridge", setOf("https://shop.example.com")) { _, message, origin, isMainFrame, _ ->
            if (isMainFrame) calls += "new: ${message.data} from $origin"
        }
        setContentView(web)
        val call = "OldBridge.hello('%s'); if (window.newBridge) newBridge.postMessage('%s');"
        val ad = "<script>${call.replace("%s", "advertisement")}</script>"
        web.loadDataWithBaseURL(
            "https://shop.example.com/", "<script>${call.replace("%s", "shop")}</script><iframe sandbox='allow-scripts' srcdoc=\"$ad\"></iframe>",
            "text/html", "utf-8", null,
        )
    }
}
