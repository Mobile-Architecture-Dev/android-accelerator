package com.androidaccelerator.p22.ch01.plain

data class Comment(val id: Int, val text: String, val replies: List<Comment> = emptyList())
