package com.androidaccelerator.p11.ch01

import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.app.usage.UsageStatsManager
import android.os.Build
import androidx.annotation.RequiresApi

/** Turns the numbers of the platform into words that a person can read in a log. */
fun reasonName(reason: Int): String = when (reason) {
    JobScheduler.PENDING_JOB_REASON_EXECUTING -> "running right now"
    JobScheduler.PENDING_JOB_REASON_APP_STANDBY -> "the app is in a low standby bucket"
    JobScheduler.PENDING_JOB_REASON_QUOTA -> "the time for jobs is used up"
    JobScheduler.PENDING_JOB_REASON_DEVICE_STATE -> "the phone is in Doze, too hot or too busy"
    JobScheduler.PENDING_JOB_REASON_BACKGROUND_RESTRICTION -> "the user restricted this app"
    JobScheduler.PENDING_JOB_REASON_CONSTRAINT_CONNECTIVITY -> "no fitting network"
    JobScheduler.PENDING_JOB_REASON_CONSTRAINT_CHARGING -> "not charging"
    JobScheduler.PENDING_JOB_REASON_CONSTRAINT_MINIMUM_LATENCY -> "too early"
    JobScheduler.PENDING_JOB_REASON_JOB_SCHEDULER_OPTIMIZATION -> "the system waits for a better moment"
    JobScheduler.PENDING_JOB_REASON_USER -> "the user stopped it"
    else -> "reason $reason"
}

/** All reasons why this job has not started. A job can wait for several things at once. */
@RequiresApi(Build.VERSION_CODES.BAKLAVA)
fun JobScheduler.whyWaiting(job: JobInfo): List<String> =
    getPendingJobReasons(job.id).map(::reasonName)

fun bucketName(bucket: Int): String = when {
    bucket <= UsageStatsManager.STANDBY_BUCKET_ACTIVE -> "active"
    bucket <= UsageStatsManager.STANDBY_BUCKET_WORKING_SET -> "working set"
    bucket <= UsageStatsManager.STANDBY_BUCKET_FREQUENT -> "frequent"
    bucket <= UsageStatsManager.STANDBY_BUCKET_RARE -> "rare"
    else -> "restricted"
}
