package com.androidaccelerator.p01.ch02.s2_variance

open class Animal(val name: String)
class Cat(name: String) : Animal(name) { fun purr() = "$name purrs" }
class Dog(name: String) : Animal(name) { fun bark() = "$name barks" }
