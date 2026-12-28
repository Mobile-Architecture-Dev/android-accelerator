package com.androidaccelerator.p01.ch01.arena

open class Notification
class PushNotification : Notification()

fun Notification.channel() = "general"
fun PushNotification.channel() = "push"

fun main() {
    val items: List<Notification> = listOf(Notification(), PushNotification())
    println(items.map { it.channel() })
}
