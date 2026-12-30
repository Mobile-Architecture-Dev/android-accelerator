package com.androidaccelerator.p11.playground

import android.Manifest
import android.app.Application
import android.app.NotificationManager
import android.app.job.JobScheduler
import android.app.usage.UsageStatsManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import androidx.work.Configuration
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.androidaccelerator.p11.ch01.bucketName
import com.androidaccelerator.p11.ch01.whyWaiting
import com.androidaccelerator.p11.ch02.SlowWorker
import com.androidaccelerator.p11.ch03.RunTrackingService
import com.androidaccelerator.p11.ch03.sendVideo
import com.androidaccelerator.p11.ch04.Delivery
import com.androidaccelerator.p11.ch04.createChannels
import com.androidaccelerator.p11.ch04.deliveryNotification
import com.androidaccelerator.p11.ch05.Plant
import com.androidaccelerator.p11.ch05.Plants
import com.androidaccelerator.p11.ch05.publishPreview
import com.androidaccelerator.p11.ch05.rememberPlant
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.concurrent.TimeUnit

private const val TAG = "Playground"

class PlaygroundApp : Application(), Configuration.Provider {
    override val workManagerConfiguration =
        Configuration.Builder().setMinimumLoggingLevel(Log.DEBUG).build()

    override fun onCreate() {
        super.onCreate()
        createChannels(this)
        Plants.put(Plant("fern", "Fern", everyDays = 3, lastWater = LocalDate.now().minusDays(5)))
        Plants.put(Plant("cactus", "Spike", everyDays = 30, lastWater = LocalDate.now()))
    }
}

/** Every button is also a command: `adb shell am start -n .../.PlaygroundActivity --es do slow`. */
class PlaygroundActivity : ComponentActivity() {
    private val actions = linkedMapOf<String, () -> Unit>(
        "slow" to { enqueue("slow", Constraints.NONE) },
        "later" to { enqueue("later", Constraints.NONE, delayMinutes = 30) },
        "charging" to { enqueue("charging", Constraints(requiresCharging = true)) },
        "network" to { enqueue("network", Constraints(requiredNetworkType = NetworkType.CONNECTED)) },
        "expedited" to { expedited() },
        "why" to { why() },
        "run" to { Log.i(TAG, "started ${RunTrackingService.start(this)}") },
        "video" to { if (Build.VERSION.SDK_INT >= 34) Log.i(TAG, "scheduled ${sendVideo(42, 5_000_000)}") },
        "delivery" to { delivery() },
        "shortcuts" to { shortcuts() },
        "preview" to { lifecycleScope.launch { publishPreview(this@PlaygroundActivity) } },
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        actions.forEach { (name, action) ->
            list.addView(Button(this).apply { text = name; setOnClickListener { action() } })
        }
        setContentView(ScrollView(this).apply { fitsSystemWindows = true; addView(list) })
        if (Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        handle(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handle(intent)
    }

    private fun handle(intent: Intent) {
        actions[intent.getStringExtra("do")]?.invoke()
    }

    private fun enqueue(name: String, constraints: Constraints, delayMinutes: Long = 0) {
        val request = OneTimeWorkRequestBuilder<SlowWorker>()
            .setInputData(workDataOf("seconds" to intent.getIntExtra("seconds", 60)))
            .setConstraints(constraints)
            .setInitialDelay(delayMinutes, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(this).enqueueUniqueWork(name, ExistingWorkPolicy.KEEP, request)
    }

    private fun expedited() {
        val request = OneTimeWorkRequestBuilder<SlowWorker>()
            .setInputData(workDataOf("seconds" to 5))
            .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
            .build()
        WorkManager.getInstance(this).enqueue(request)
    }

    private fun why() {
        val bucket = getSystemService(UsageStatsManager::class.java).appStandbyBucket
        Log.i(TAG, "bucket: ${bucketName(bucket)}")
        if (Build.VERSION.SDK_INT < 36) return
        val scheduler = getSystemService(JobScheduler::class.java)
        scheduler.pendingJobsInAllNamespaces.forEach { (namespace, jobs) ->
            val inNamespace = if (namespace == null) scheduler else scheduler.forNamespace(namespace)
            jobs.forEach { Log.i(TAG, "job ${it.id} waits: ${inNamespace.whyWaiting(it)}") }
        }
    }

    private fun delivery() {
        val notification = deliveryNotification(this, Delivery("Pasta Nonna", 12, 55))
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(3, notification)
        if (Build.VERSION.SDK_INT >= 36) {
            Log.i(TAG, "may promote ${manager.canPostPromotedNotifications()}, fits ${notification.hasPromotableCharacteristics()}")
        }
    }

    private fun shortcuts() {
        repeat(30) { rememberPlant(this, Plant("p$it", "Plant $it", 3, LocalDate.now())) }
        val all = androidx.core.content.pm.ShortcutManagerCompat.getDynamicShortcuts(this)
        Log.i(TAG, "pushed 30 shortcuts, kept ${all.size}: ${all.map { it.id }}")
    }
}
