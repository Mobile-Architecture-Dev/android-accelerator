package com.androidaccelerator.p06.ch04.feed

sealed interface FeedItem { val id: String }

data class Day(val name: String) : FeedItem { override val id get() = "day $name" }
data class Post(override val id: String, val text: String, val minutes: Int) : FeedItem

val sample: List<FeedItem> = listOf("Monday", "Tuesday", "Wednesday").flatMap { day ->
    listOf(Day(day)) + List(20) { Post("$day $it", "$day, post $it", minutes = it * 7 % 60) }
}

/** For the tests: who ran, and how often. */
object Runs {
    val rows = mutableListOf<String>()
    var sorts = 0
}
