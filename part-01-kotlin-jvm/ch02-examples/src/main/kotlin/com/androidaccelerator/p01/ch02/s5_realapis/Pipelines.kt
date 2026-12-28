package com.androidaccelerator.p01.ch02.s5_realapis

import com.androidaccelerator.p01.ch02.s2_variance.Animal
import com.androidaccelerator.p01.ch02.s2_variance.Cat
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.toList

suspend fun names(animals: Flow<Animal>): List<String> = animals.toList().map { it.name }

suspend fun catNames(cats: Flow<Cat>): List<String> = names(cats)      // 👈 Flow<out T>

val byName: Comparator<Animal> = compareBy { it.name }

fun sortCats(cats: List<Cat>): List<Cat> = cats.sortedWith(byName)     // 👈 Comparator<in T>
