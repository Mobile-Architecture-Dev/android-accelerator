package com.androidaccelerator.p01.ch01.s3_functions

data class SignUpForm(val name: String, val email: String, val city: String)

infix fun String.labelled(label: String): String = "$label: $this"

fun validate(form: SignUpForm): List<String> {
    val errors = mutableListOf<String>()
    fun requireFilled(value: String, field: String) {      // 👈 sees `errors`
        if (value.isBlank()) errors += "can't be empty" labelled field
    }
    requireFilled(form.name, "Name")
    requireFilled(form.email, "Email")
    requireFilled(form.city, "City")
    return errors
}
