package com.androidaccelerator.p02.ch08.s1_rx

import io.reactivex.rxjava3.core.Completable
import io.reactivex.rxjava3.core.Maybe
import io.reactivex.rxjava3.core.Observable
import io.reactivex.rxjava3.core.Single

/** A typical API from 2017. The return type tells you how many values to expect. */
interface Shop {
    fun product(id: String): Single<String>          // one value, or an error
    fun coupon(user: String): Maybe<String>          // one value, none, or an error
    fun buy(id: String): Completable                 // done, or an error
    fun prices(id: String): Observable<Int>          // many values
}
