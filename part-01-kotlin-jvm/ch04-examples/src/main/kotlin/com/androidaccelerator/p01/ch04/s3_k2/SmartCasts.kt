package com.androidaccelerator.p01.ch04.s3_k2

sealed interface Media { val title: String }
class Song(override val title: String, val artist: String) : Media
class Podcast(override val title: String, val host: String) : Media

fun subtitle(item: Any): String {
    val isSong = item is Song
    if (isSong) return item.artist
    if (item is Podcast || item is Media) return item.title
    return ""
}
