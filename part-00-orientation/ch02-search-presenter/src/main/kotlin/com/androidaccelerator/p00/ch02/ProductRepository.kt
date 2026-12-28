package com.androidaccelerator.p00.ch02

fun interface ProductRepository {
    suspend fun search(query: String): List<String>
}
