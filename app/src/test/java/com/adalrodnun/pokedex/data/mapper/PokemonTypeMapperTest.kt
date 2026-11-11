package com.adalrodnun.pokedex.data.mapper

import com.adalrodnun.pokedex.domain.model.PokemonType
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
}
