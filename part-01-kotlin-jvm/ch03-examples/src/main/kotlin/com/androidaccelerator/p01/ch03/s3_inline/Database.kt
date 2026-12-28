package com.androidaccelerator.p01.ch03.s3_inline

class Database {
    val log = mutableListOf<String>()
    fun begin() { log += "begin" }
    fun commit() { log += "commit" }
    fun rollback() { log += "rollback" }
}
