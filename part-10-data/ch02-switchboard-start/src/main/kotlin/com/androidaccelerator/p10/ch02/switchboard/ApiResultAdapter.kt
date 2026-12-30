package com.androidaccelerator.p10.ch02.switchboard

import java.lang.reflect.Type
import retrofit2.CallAdapter
import retrofit2.Retrofit

/** Lets an interface say `suspend fun song(): ApiResult<Song>`. */
class ApiResultAdapterFactory : CallAdapter.Factory() {
    // TODO 1: a suspend fun arrives here as Call<ApiResult<Song>>. Is it ours? If not: null
    // TODO 2: an adapter whose responseType() is Song, and that wraps the Call<Song>
    // TODO 3: the wrapper turns 404, IOException and a broken body into values
    override fun get(returnType: Type, annotations: Array<Annotation>, retrofit: Retrofit): CallAdapter<*, *>? = null
}
