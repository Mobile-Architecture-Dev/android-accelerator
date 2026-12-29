package com.androidaccelerator.p04.ch03

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.activity.ComponentActivity
import java.util.concurrent.CopyOnWriteArrayList

/** An activity that tells [Tasks] when it comes, goes, and gets a new intent. */
abstract class Screen : ComponentActivity() {
    private val name = javaClass.simpleName.removeSuffix("Screen")
    var label = ""; private set

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        label = Tasks.enter(this, name)
        setContentView(TextView(this).apply { text = label; textSize = 40f })
    }
    override fun onNewIntent(intent: Intent) { super.onNewIntent(intent); setIntent(intent); Tasks.events += "$label onNewIntent" }
    override fun onDestroy() { Tasks.leave(this); super.onDestroy() }
}

/** All living screens, in the order of their creation. Each gets a number, so that you see whether it's the same one. */
object Tasks {
    val events = CopyOnWriteArrayList<String>()
    private val alive = CopyOnWriteArrayList<Screen>()
    private var count = 0

    fun enter(screen: Screen, name: String): String { alive += screen; return "$name#${++count}".also { events += "$it onCreate" } }
    fun leave(screen: Screen) { alive -= screen; events += "${screen.label} onDestroy" }
    fun living(): List<Screen> = alive.filter { !it.isFinishing }
    fun reset() { count = 0; events.clear() }

    /** Such as `[Home#1, Article#2] [Player#3]`: one bracket for each task. */
    fun picture(): String = living().groupBy { it.taskId }.values.joinToString(" ") { task -> "[${task.joinToString { it.label }}]" }
}

class HomeScreen : Screen()
class ArticleScreen : Screen()
class TopScreen : Screen()
class TaskScreen : Screen()
class OwnTaskScreen : Screen()
class InstanceScreen : Screen()
class PerTaskScreen : Screen()
class GuestScreen : Screen()
class ReachableScreen : Screen()
class ForgottenScreen : Screen()
