package com.androidaccelerator.p09.ch05.courier

data class Request(val method: String, val path: String, val headers: Map<String, String> = emptyMap())
data class Response(val code: Int, val body: String)

/** A station that a request passes on its way. */
fun interface Interceptor {
    fun intercept(chain: Chain): Response

    interface Chain {
        val request: Request
        fun proceed(request: Request): Response
    }
}

/** `{}` stands for the next argument. */
@Target(AnnotationTarget.FUNCTION)
annotation class Get(val path: String)
