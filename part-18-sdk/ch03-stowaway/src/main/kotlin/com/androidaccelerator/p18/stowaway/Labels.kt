package com.androidaccelerator.p18.stowaway

import com.google.gson.Gson

class Label(val city: String = "")

object Labels { fun city(json: String): String = Gson().fromJson(json, Label::class.java).city }
