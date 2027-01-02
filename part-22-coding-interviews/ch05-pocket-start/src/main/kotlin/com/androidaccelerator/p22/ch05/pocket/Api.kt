package com.androidaccelerator.p22.ch05.pocket

import java.io.IOException
import kotlinx.coroutines.delay

/** What the backend sends. The amount is a text, such as "-12.30". */
data class TransactionDto(val id: String, val title: String, val amount: String)

interface TransactionsApi {
    /** Throws an IOException without a network. */
    suspend fun lastMonth(): List<TransactionDto>
}

enum class Status { LOADING, READY, FAILED }
data class PocketRow(val id: String, val title: String, val amount: String)
data class PocketState(val status: Status = Status.LOADING, val rows: List<PocketRow> = emptyList(), val balance: String = "", val query: String = "")

class FakeTransactionsApi : TransactionsApi {
    private var requests = 0
    override suspend fun lastMonth(): List<TransactionDto> {
        delay(700)
        if (++requests % 2 == 0) throw IOException("No network")
        return listOf(
            TransactionDto("1", "Salary", "2100.00"), TransactionDto("2", "Rent", "-900.00"),
            TransactionDto("3", "Tea", "-4.10"), TransactionDto("4", "Tea", "-4.10"), TransactionDto("5", "Bus", "-2.20"),
        )
    }
}
