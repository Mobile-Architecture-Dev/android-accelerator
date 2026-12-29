package com.androidaccelerator.p07.ch03.link

import androidx.navigation3.runtime.NavBackStack

/** Decides which screens lie on the stack. Knows nothing about UI. */
class Router(private val backStack: NavBackStack<Screen>, private val session: Session) {

    /** A link has arrived, from the outside. */
    fun openLink(url: String) {
        val target = parseLink(url) ?: Home
        if (session.isLoggedIn) backStack.add(target) else backStack.add(Login())
    }

    fun open(screen: Screen) {
        backStack.add(screen)
    }

    fun loggedIn() {
        backStack.clear()
        backStack.add(Home)
    }

    /** The server said 401. */
    fun sessionExpired() {
        backStack.clear()
        backStack.add(Login())
    }

    fun back() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }
}
