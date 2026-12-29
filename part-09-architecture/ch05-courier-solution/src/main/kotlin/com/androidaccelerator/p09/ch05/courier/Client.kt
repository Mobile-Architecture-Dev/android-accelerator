package com.androidaccelerator.p09.ch05.courier

import java.lang.reflect.Method
import java.lang.reflect.Proxy

class Client(private val stations: List<Interceptor>) {
    fun send(request: Request): Response = RealChain(0, request).proceed(request)

    /** One chain object per position. Its only knowledge is: who comes next? */
    private inner class RealChain(private val index: Int, override val request: Request) : Interceptor.Chain {
        override fun proceed(request: Request): Response {
            val station = stations.getOrNull(index) ?: error("Nobody has answered ${request.path}")
            return station.intercept(RealChain(index + 1, request))
        }
    }

    /** Java makes a class that has all methods of [type], and sends every call to our lambda. */
    fun <T : Any> create(type: Class<T>): T = type.cast(
        Proxy.newProxyInstance(type.classLoader, arrayOf(type)) { proxy, method, args ->
            val arguments = args.orEmpty()
            if (method.declaringClass == Any::class.java) likeAnObject(type, proxy, method, arguments)
            else send(method.toRequest(arguments)).body
        },
    )

    private fun likeAnObject(type: Class<*>, proxy: Any, method: Method, args: Array<out Any?>): Any = when (method.name) {
        "equals" -> proxy === args[0]
        "hashCode" -> System.identityHashCode(proxy)
        else -> "${type.simpleName}, made by courier"
    }

    private fun Method.toRequest(args: Array<out Any?>): Request {
        val template = requireNotNull(getAnnotation(Get::class.java)) { "$name has no @Get" }.path
        return Request("GET", args.fold(template) { path, arg -> path.replaceFirst("{}", arg.toString()) })
    }
}
