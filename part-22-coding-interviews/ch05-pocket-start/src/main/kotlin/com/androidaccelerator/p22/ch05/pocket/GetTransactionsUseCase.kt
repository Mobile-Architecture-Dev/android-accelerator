package com.androidaccelerator.p22.ch05.pocket

interface TransactionsRepository { suspend fun getTransactions(): List<TransactionDto> }

class TransactionsRepositoryImpl(private val api: TransactionsApi) : TransactionsRepository {
    override suspend fun getTransactions() = api.lastMonth()
}

class GetTransactionsUseCase(private val repository: TransactionsRepository) : BaseUseCase<Unit, List<TransactionDto>>() {
    override suspend fun execute(params: Unit) = repository.getTransactions()
}
