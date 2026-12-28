package com.androidaccelerator.p03.ch03

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Cake(val name: String, val layers: Int, val toppings: List<String>) : Parcelable

/** The same data, the Java way. */
data class SerializableCake(val name: String, val layers: Int, val toppings: List<String>) : java.io.Serializable
