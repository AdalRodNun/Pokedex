package com.adalrodnun.pokedex.data.mapper

import com.adalrodnun.pokedex.domain.model.PokemonType
import com.adalrodnun.pokedex.domain.model.StatType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PokemonTypeMapperTest {

    @Test
    fun `GIVEN an api type name in any case, WHEN mapped, THEN returns the matching type`() {
        // Given
        val lowercase = "fire"
        val uppercase = "FIRE"

        // When
        val fromLowercase = lowercase.toPokemonType()
        val fromUppercase = uppercase.toPokemonType()

        // Then
        assertEquals(PokemonType.FIRE, fromLowercase)
        assertEquals(PokemonType.FIRE, fromUppercase)
    }

    @Test
    fun `GIVEN an unknown type name, WHEN mapped, THEN returns null`() {
        // Given
        val unknownNames = listOf("stellar", "shadow")

        // When
        val result = unknownNames.map { it.toPokemonType() }

        // Then
        result.forEach { assertNull(it) }
    }

    @Test
    fun `GIVEN a hyphenated stat name, WHEN mapped, THEN returns the matching stat`() {
        // Given
        val names = listOf("hp", "special-attack", "special-defense")

        // When
        val result = names.map { it.toStatType() }

        // Then
        assertEquals(listOf(StatType.HP, StatType.SPECIAL_ATTACK, StatType.SPECIAL_DEFENSE), result)
    }

    @Test
    fun `GIVEN an unknown stat name, WHEN mapped, THEN returns null`() {
        // Given
        val unknownNames = listOf("accuracy", "evasion")

        // When
        val result = unknownNames.map { it.toStatType() }

        // Then
        result.forEach { assertNull(it) }
    }
}
