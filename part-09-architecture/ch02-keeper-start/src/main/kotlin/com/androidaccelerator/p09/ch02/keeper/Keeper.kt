package com.androidaccelerator.p09.ch02.keeper

import android.app.Activity

/** Our own little ViewModel. */
abstract class Keepable {
    open fun onCleared() {}
}

/** Our own little ViewModelStore. */
class Store {
    // TODO 1: remember what was created, by its key
    fun <T : Keepable> getOrCreate(key: String, create: () -> T): T = create()

    // TODO 2: tell everyone that it's over, and forget them
    fun clear() {}
}

/** Our own little ComponentActivity. Below it, there's no AndroidX any more, only the framework. */
@Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
abstract class KeeperActivity : Activity() {
    // TODO 3: where does the store come from after a rotation?
    val store = Store()

    // TODO 4: what do we hand over to our successor? And when do we clear?
}
