package com.androidaccelerator.p10.ch02.switchboard

import java.io.IOException
import java.lang.reflect.ParameterizedType
import java.lang.reflect.Type
import okhttp3.Request
import okio.Timeout
import retrofit2.Call
import retrofit2.CallAdapter
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit

/** Lets an interface say `suspend fun song(): ApiResult<Song>`. */
class ApiResultAdapterFactory : CallAdapter.Factory() {
    override fun get(returnType: Type, annotations: Array<Annotation>, retrofit: Retrofit): CallAdapter<*, *>? {
        if (getRawType(returnType) != Call::class.java) return null      // a suspend fun arrives as Call<…>
        val inner = getParameterUpperBound(0, returnType as ParameterizedType)
        if (getRawType(inner) != ApiResult::class.java) return null      // 👈 not ours: the next factory may try
        return Adapter<Any>(getParameterUpperBound(0, inner as ParameterizedType))
    }

    private class Adapter<T : Any>(private val bodyType: Type) : CallAdapter<T, Call<ApiResult<T>>> {
        override fun responseType() = bodyType                           // 👈 the converter shall make a T
        override fun adapt(call: Call<T>): Call<ApiResult<T>> = ApiResultCall(call)
    }
}

private class ApiResultCall<T : Any>(private val call: Call<T>) : Call<ApiResult<T>> {
    override fun enqueue(callback: Callback<ApiResult<T>>) = call.enqueue(object : Callback<T> {
        override fun onResponse(call: Call<T>, response: Response<T>) = answer(response.toResult())
        override fun onFailure(call: Call<T>, t: Throwable) =
            answer(if (t is IOException) ApiResult.NoConnection(t) else ApiResult.Unreadable(t))
        private fun answer(result: ApiResult<T>) = callback.onResponse(this@ApiResultCall, Response.success(result))
    })

    override fun execute(): Response<ApiResult<T>> = Response.success(
        try { call.execute().toResult() } catch (e: IOException) { ApiResult.NoConnection(e) },
    )

    private fun Response<T>.toResult(): ApiResult<T> {
        val body = body()
        return if (isSuccessful && body != null) ApiResult.Ok(body) else ApiResult.HttpError(code(), errorBody()?.string().orEmpty())
    }

    override fun clone(): Call<ApiResult<T>> = ApiResultCall(call.clone())
    override fun isExecuted() = call.isExecuted
    override fun cancel() = call.cancel()
    override fun isCanceled() = call.isCanceled
    override fun request(): Request = call.request()
    override fun timeout(): Timeout = call.timeout()
}
