package com.androidaccelerator.p01.ch04.s1_language

fun productSchema(name: String): String = $$"""
    {
      "$schema": "https://json-schema.org/draft/2020-12/schema",
      "title": "$${name}",
      "type": "object"
    }
""".trimIndent()

fun priceTag(amount: Int): String = $$"US$$$amount"
