package com.androidaccelerator.p01.ch02.s5_realapis

import com.androidaccelerator.p01.ch02.s2_variance.Animal

fun feedAll(animals: List<Animal>): Int = animals.size

fun feedAllExact(animals: List<@JvmSuppressWildcards Animal>): Int = animals.size

fun rename(names: List<String>): Int = names.size

fun rescued(): List<Animal> = emptyList()

fun addTo(animals: MutableList<Animal>): Int = animals.size
