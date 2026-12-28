@file:OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)

package com.androidaccelerator.p02.ch08.s2_mapping

import io.reactivex.rxjava3.core.Observable
import io.reactivex.rxjava3.core.Scheduler
import io.reactivex.rxjava3.core.Single
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import java.util.concurrent.TimeUnit.MILLISECONDS

fun rxSearch(typed: Observable<String>, search: (String) -> Single<String>, clock: Scheduler): Observable<String> =
    typed
        .debounce(300, MILLISECONDS, clock)
        .distinctUntilChanged()
        .switchMapSingle { query -> search(query).onErrorReturnItem("offline") }

fun flowSearch(typed: Flow<String>, search: suspend (String) -> String): Flow<String> =
    typed
        .debounce(300)
        .distinctUntilChanged()
        .flatMapLatest { query -> flow { emit(search(query)) }.catch { emit("offline") } }
