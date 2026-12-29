package com.androidaccelerator.p09.ch03

import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** MVP: the presenter gives orders, and the view carries them out. */
interface TrainsView {
    fun showLoading()
    fun showTrains(trains: List<Train>)
    fun showError(message: String)
}

class TrainsPresenter(private val server: TrainServer, private val scope: CoroutineScope) {
    private var view: TrainsView? = null
    fun attach(view: TrainsView) { this.view = view }
    fun detach() { view = null } // 👈 forget this once, and the activity leaks

    fun search(station: String) {
        view?.showLoading()
        scope.launch {
            try { val trains = server.next(station); view?.showTrains(trains) } // 👈 no view at the moment? Then the order is lost
            catch (e: IOException) { view?.showError("No connection") }
        }
    }
}
