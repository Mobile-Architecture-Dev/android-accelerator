package com.androidaccelerator.p22.ch05.pocket

abstract class BaseUseCase<in Params, out Result> {
    protected abstract suspend fun execute(params: Params): Result
    suspend operator fun invoke(params: Params): Result = execute(params)
}
