package com.androidaccelerator.p01.ch02.s4_reified

sealed interface FeedItem
data class Post(val text: String) : FeedItem
data class Banner(val url: String) : FeedItem

fun findBanner(items: List<FeedItem>): Banner? = items.firstOf<Banner>()
