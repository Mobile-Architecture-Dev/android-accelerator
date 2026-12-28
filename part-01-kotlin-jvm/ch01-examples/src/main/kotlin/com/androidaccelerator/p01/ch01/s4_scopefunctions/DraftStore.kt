package com.androidaccelerator.p01.ch01.s4_scopefunctions

interface DraftStore { fun current(): String? }
fun interface Uploader { fun upload(draft: String): String? }
