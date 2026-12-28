package com.androidaccelerator.p01.ch01.s4_scopefunctions

data class Job(var name: String = "", var retries: Int = 0)

fun demoScopes(rawName: String?) {
    val job = Job().apply {                     // configure → returns the Job
        name = "sync"
        retries = 3
    }.also { println("Created $it") }           // side job → returns the Job

    val length: Int? = rawName?.let { it.trim().length }   // transform if not null

    val summary = with(job) { "$name (max $retries retries)" }  // group calls → String

    val isValid = job.run { name.isNotEmpty() && retries in 0..5 }  // compute → Boolean
    println("$length $summary $isValid")
}
