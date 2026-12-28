package com.androidaccelerator.p01.ch04.s4_policy

@RequiresOptIn(
    message = "Search ranking is still changing. Ask the search team before you ship it.",
    level = RequiresOptIn.Level.ERROR,
)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION)
annotation class ExperimentalSearchApi

@ExperimentalSearchApi
fun rankResults(results: List<String>): List<String> = results.sortedBy { it.length }

@OptIn(ExperimentalSearchApi::class)
fun suggestions(all: List<String>): List<String> = rankResults(all).take(3)
