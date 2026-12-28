package com.androidaccelerator.p03.ch07

/** The smallest possible native library. It counts bags. */
class Baggage {
    external fun checkIn(): Int

    companion object {
        init { System.loadLibrary("baggage") }
    }
}
