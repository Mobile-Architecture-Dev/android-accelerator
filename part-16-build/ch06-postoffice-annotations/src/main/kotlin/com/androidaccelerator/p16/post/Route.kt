package com.androidaccelerator.p16.post

/** The address of a screen, such as `orders/{id}`. Each `{name}` has to be a property of the class. */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.SOURCE)
annotation class Route(val path: String)
