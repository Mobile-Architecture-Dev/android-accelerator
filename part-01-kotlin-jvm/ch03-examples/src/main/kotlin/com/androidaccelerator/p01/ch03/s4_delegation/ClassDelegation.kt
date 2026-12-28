package com.androidaccelerator.p01.ch03.s4_delegation

interface OrderRepository {
    fun find(id: String): String
    fun findAll(ids: List<String>): List<String>
}

class RemoteOrderRepository : OrderRepository {
    override fun find(id: String) = "remote:$id"
    override fun findAll(ids: List<String>) = ids.map { find(it) }
}

class CachingOrderRepository(private val origin: OrderRepository) : OrderRepository by origin {
    private val cache = mutableMapOf<String, String>()
    val cachedIds: Set<String> get() = cache.keys
    override fun find(id: String) = cache.getOrPut(id) { origin.find(id) }
}
