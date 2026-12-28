package com.androidaccelerator.p01.ch06.s1_lifetimes

class Photo(val name: String) {
    val pixels = ByteArray(1_000_000)
}

fun nameLength(): Int {
    val photo = Photo("beach.jpg")      // the Photo is on the heap, `photo` is on the stack
    val length = photo.name.length
    return length                       // the frame is gone, so nobody can reach the Photo
}

/** Every search is kept for as long as the process lives. */
object SearchHistory {
    private val results = mutableListOf<Photo>()
    fun remember(photo: Photo) { results += photo }
    val size get() = results.size
}

/** The same feature with an upper limit. */
class RecentPhotos(private val max: Int) {
    private val photos = ArrayDeque<Photo>()
    fun remember(photo: Photo) {
        photos.addLast(photo)
        if (photos.size > max) photos.removeFirst()
    }
    val size get() = photos.size
}
