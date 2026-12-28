package com.androidaccelerator.p01.ch01.s8_extensions

open class Shape
class Circle : Shape()

fun Shape.label() = "shape"
fun Circle.label() = "circle"

fun describe(shape: Shape) = shape.label()

fun main() {
    println(describe(Circle()))
    println(Circle().label())
}
