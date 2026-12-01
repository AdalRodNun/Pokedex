package com.adalrodnun.pokedex.util

fun Int.toRomanNumeral(): String {
    if (this !in 1..39) return toString()
    var remaining = this
    return buildString {
        for ((value, symbol) in ROMAN_NUMERALS) {
            while (remaining >= value) {
                append(symbol)
                remaining -= value
            }
        }
    }
}

private val ROMAN_NUMERALS = listOf(10 to "X", 9 to "IX", 5 to "V", 4 to "IV", 1 to "I")
