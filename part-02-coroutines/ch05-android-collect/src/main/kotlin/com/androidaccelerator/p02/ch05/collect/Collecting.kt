package com.androidaccelerator.p02.ch05.collect

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/** Collects until `onDestroy`, also in the background. */
fun LifecycleOwner.showAlways(places: Flow<Int>, show: (Int) -> Unit): Job =
    lifecycleScope.launch {
        places.collect(show)
    }

/** Deprecated: in the background it only pauses. The flow above stays active. */
@Suppress("DEPRECATION")
fun LifecycleOwner.showPaused(places: Flow<Int>, show: (Int) -> Unit): Job =
    lifecycleScope.launchWhenStarted {
        places.collect(show)
    }

/** Cancels the collection in `onStop`, and starts a new one in `onStart`. */
fun LifecycleOwner.showWhileVisible(places: Flow<Int>, show: (Int) -> Unit): Job =
    lifecycleScope.launch {
        repeatOnLifecycle(Lifecycle.State.STARTED) {
            places.collect(show)
        }
    }
