package com.androidaccelerator.p09.ch08

/** What the platform offers to its guests. Everything that isn't in here, a mini app can't do. */
interface PlatformServices { fun pay(cents: Int): Boolean; fun log(event: String) }

interface MiniApp { val id: String; val minPlatform: Int; fun start(platform: PlatformServices): String }

class SuperApp(private val version: Int, private val services: (String) -> PlatformServices) {
    private val apps = mutableMapOf<String, MiniApp>()

    fun install(app: MiniApp): Boolean {
        if (app.minPlatform > version) return false // 👈 say no early, instead of crashing late
        require(app.id !in apps) { "There are two of ${app.id}" }
        apps[app.id] = app
        return true
    }

    /** A guest that falls over doesn't take the house with it. At least for exceptions: memory and threads are still shared. */
    fun open(id: String): String {
        val app = apps[id] ?: return "Not available"
        return try { app.start(services(id)) } catch (e: Exception) { services(id).log("crash ${e.message}"); "$id is taking a break" }
    }
}
