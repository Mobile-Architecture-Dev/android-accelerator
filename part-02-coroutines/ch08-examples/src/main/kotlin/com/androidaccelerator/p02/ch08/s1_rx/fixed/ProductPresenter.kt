package com.androidaccelerator.p02.ch08.s1_rx.fixed

import com.androidaccelerator.p02.ch08.s1_rx.Shop
import io.reactivex.rxjava3.core.Scheduler
import io.reactivex.rxjava3.disposables.CompositeDisposable
import io.reactivex.rxjava3.schedulers.Schedulers

class ProductPresenter(private val shop: Shop, private val main: Scheduler) {
    private val disposables = CompositeDisposable()

    /** Called in onStart. */
    fun start(show: (Int) -> Unit, showError: (Throwable) -> Unit) {
        disposables.add(
            shop.prices("42")
                .subscribeOn(Schedulers.io())
                .observeOn(main)
                .subscribe({ show(it) }, { showError(it) })
        )
    }

    /** Called in onStop. */
    fun stop() = disposables.clear()
}
