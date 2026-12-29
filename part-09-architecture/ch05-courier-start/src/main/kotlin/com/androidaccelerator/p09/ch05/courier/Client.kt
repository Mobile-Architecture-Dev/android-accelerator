package com.androidaccelerator.p09.ch05.courier

class Client(private val stations: List<Interceptor>) {
    // TODO 1: a chain that knows who comes next. Right now, only the first station is asked
    fun send(request: Request): Response = stations.first().intercept(object : Interceptor.Chain {
        override val request = request
        override fun proceed(request: Request) = Response(404, "")
    })

    // TODO 5: java.lang.reflect.Proxy.newProxyInstance
    fun <T : Any> create(type: Class<T>): T = TODO("a ${type.simpleName} that nobody has written")
}
