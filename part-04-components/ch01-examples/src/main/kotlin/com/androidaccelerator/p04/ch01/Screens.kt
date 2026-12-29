package com.androidaccelerator.p04.ch01

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.lifecycle.LifecycleEventObserver

/** An activity that announces each callback. */
abstract class TalkingScreen(private val name: String) : ComponentActivity() {
    private fun say(callback: String) = Script.note("$name $callback")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(TextView(this).apply { text = name; textSize = 40f })
        say(if (savedInstanceState == null) "onCreate" else "onCreate(bundle)")
    }
    override fun onStart() { super.onStart(); say("onStart") }
    override fun onRestoreInstanceState(state: Bundle) { super.onRestoreInstanceState(state); say("onRestoreInstanceState") }
    override fun onResume() { super.onResume(); say("onResume") }
    override fun onPause() { super.onPause(); say("onPause") }
    override fun onStop() { super.onStop(); say("onStop") }
    override fun onSaveInstanceState(state: Bundle) { super.onSaveInstanceState(state); say("onSaveInstanceState") }
    override fun onRestart() { super.onRestart(); say("onRestart") }
    override fun onDestroy() { super.onDestroy(); say("onDestroy, finishing $isFinishing, rotating $isChangingConfigurations") }
    override fun onUserLeaveHint() { super.onUserLeaveHint(); say("onUserLeaveHint") }
    override fun onNewIntent(intent: Intent) { super.onNewIntent(intent); say("onNewIntent") }
}

class ScreenA : TalkingScreen("A")
class ScreenB : TalkingScreen("B")
class GlassScreen : TalkingScreen("Glass")

/** Who's first: the callback of the activity, or the observer? */
class OrderScreen : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycle.addObserver(LifecycleEventObserver { _, event -> Script.note("observer $event") })
        Script.note("activity onCreate, ${lifecycle.currentState}")
    }
    override fun onStart() { super.onStart(); Script.note("activity onStart, ${lifecycle.currentState}") }
    override fun onResume() { super.onResume(); Script.note("activity onResume, ${lifecycle.currentState}") }
    override fun onPause() { super.onPause(); Script.note("activity onPause, ${lifecycle.currentState}") }
    override fun onStop() { super.onStop(); Script.note("activity onStop, ${lifecycle.currentState}") }
    override fun onDestroy() { super.onDestroy(); Script.note("activity onDestroy, ${lifecycle.currentState}") }
}

/** It leaves before it has started. */
class BouncerScreen : TalkingScreen("Bouncer") {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); finish() }
}
