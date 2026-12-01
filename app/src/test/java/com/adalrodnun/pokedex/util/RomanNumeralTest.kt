package com.adalrodnun.pokedex.util

import org.junit.Assert.assertEquals
import org.junit.Test

class RomanNumeralTest {

    @Test
    fun `GIVEN the current generations, WHEN converted to roman numerals, THEN returns I to IX`() {
        // Given
        val generations = 1..9

        // When
        val numerals = generations.map { it.toRomanNumeral() }

        // Then
        assertEquals(listOf("I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX"), numerals)
    }

    @Test
    fun `GIVEN future generations, WHEN converted to roman numerals, THEN combines the symbols`() {
        // Given
        val generations = listOf(10, 14, 19, 24, 39)

        // When
        val numerals = generations.map { it.toRomanNumeral() }

        // Then
        assertEquals(listOf("X", "XIV", "XIX", "XXIV", "XXXIX"), numerals)
    }

    @Test
    fun `GIVEN a number outside 1 to 39, WHEN converted to a roman numeral, THEN keeps the arabic digits`() {
        // Given
        val numbers = listOf(0, -1, 40)

        // When
        val numerals = numbers.map { it.toRomanNumeral() }

        // Then
        assertEquals(listOf("0", "-1", "40"), numerals)
    }
}
