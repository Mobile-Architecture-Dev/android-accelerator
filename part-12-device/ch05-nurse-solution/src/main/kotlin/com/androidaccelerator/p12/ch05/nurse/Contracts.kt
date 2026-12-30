package com.androidaccelerator.p12.ch05.nurse

/** The radio link to a small device. It can do one thing at a time, and it does not warn you. */
interface Link {
    /** False when it did not even start. Otherwise the answer comes later, through [PatientNurse.onAnswer]. */
    fun start(request: String): Boolean
    fun close()
}

open class LinkException(message: String) : Exception(message)
class RefusedException(request: String) : LinkException("$request was not started")
class LinkLostException : LinkException("The link is gone")
