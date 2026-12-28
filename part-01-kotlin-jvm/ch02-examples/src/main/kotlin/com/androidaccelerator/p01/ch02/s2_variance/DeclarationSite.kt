package com.androidaccelerator.p01.ch02.s2_variance

interface Shelter<out T> {          // only hands animals out
    fun adopt(): T
}

interface Vet<in T> {               // only takes animals in
    fun treat(patient: T): String
}

class CatShelter : Shelter<Cat> {
    override fun adopt() = Cat("Miso")
}

class GeneralVet : Vet<Animal> {
    override fun treat(patient: Animal) = "${patient.name} is fine"
}

fun visit() {
    val anyShelter: Shelter<Animal> = CatShelter()   // 👈 out: a cat shelter is an animal shelter
    val catVet: Vet<Cat> = GeneralVet()              // 👈 in: an animal vet is a cat vet
    println(anyShelter.adopt().name)
    println(catVet.treat(Cat("Miso")))
}
