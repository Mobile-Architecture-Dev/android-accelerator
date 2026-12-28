package com.androidaccelerator.p01.ch03.bytecode

fun visitWords(words: List<String>, visit: (String) -> Unit) {
    for (word in words) visit(word)
}

fun countLongWords(words: List<String>): Int {
    var count = 0
    visitWords(words) { if (it.length > 5) count++ }
    return count
}
