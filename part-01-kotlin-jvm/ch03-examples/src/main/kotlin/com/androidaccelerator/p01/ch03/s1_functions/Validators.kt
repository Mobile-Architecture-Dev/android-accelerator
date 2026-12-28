package com.androidaccelerator.p01.ch03.s1_functions

fun interface FieldValidator {
    fun errorFor(input: String): String?            // null means valid
}

val notBlank = FieldValidator { if (it.isBlank()) "Can't be empty" else null }

fun maxLength(limit: Int) = FieldValidator { input ->
    if (input.length > limit) "At most $limit characters" else null
}

fun firstError(input: String, validators: List<FieldValidator>): String? =
    validators.firstNotNullOfOrNull { it.errorFor(input) }
