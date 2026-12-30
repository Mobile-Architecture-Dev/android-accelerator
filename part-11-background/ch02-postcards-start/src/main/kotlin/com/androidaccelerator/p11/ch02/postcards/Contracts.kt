package com.androidaccelerator.p11.ch02.postcards

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters

/** The print shop. It prints one card for every key that it has not seen before. */
interface PrintShop {
    /** Throws IOException when the network is bad and AddressException when the address is wrong. */
    suspend fun print(cardId: String, key: String)
}

class AddressException : Exception("We cannot find this address")

class PostcardWorkerFactory(private val shop: PrintShop) : WorkerFactory() {
    override fun createWorker(
        appContext: Context,
        workerClassName: String,
        workerParameters: WorkerParameters,
    ): ListenableWorker? = when (workerClassName) {
        PrintWorker::class.java.name -> PrintWorker(appContext, workerParameters, shop)
        else -> null
    }
}
