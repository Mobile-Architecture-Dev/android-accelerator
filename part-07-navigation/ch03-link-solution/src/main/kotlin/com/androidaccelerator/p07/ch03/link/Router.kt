package com.androidaccelerator.p07.ch03.link

import androidx.navigation3.runtime.NavBackStack

/** Decides which screens lie on the stack. Knows nothing about UI. */
class Router(private val backStack: NavBackStack<Screen>, private val session: Session) {

    /** A link has arrived, from the outside. */
    fun openLink(url: String) {
        val target = parseLink(url) ?: return
        backStack.clear()
        backStack.add(Home)
        open(target)
    }

    /** All ways lead through here, so there's only one place that checks the login. */
    fun open(screen: Screen) {
        backStack.add(if (screen is Private && !session.isLoggedIn) Login(next = screen) else screen)
    }

    fun loggedIn() {
        val login = backStack.removeAt(backStack.lastIndex) as? Login
        login?.next?.let(::open)
    }

    /** The server said 401. Whatever's private gives way to the login, and comes back afterwards. */
    fun sessionExpired() {
        val here = backStack.last() as? Private ?: return
        backStack[backStack.lastIndex] = Login(next = here)
    }

    fun back() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }
}
