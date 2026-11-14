package com.adalrodnun.pokedex.data.mapper

import com.adalrodnun.pokedex.domain.model.StatType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PokemonStatMapperTest {

    @Test
    fun `GIVEN every stat name from the API, WHEN mapped, THEN returns the matching StatType`() {
        // Given
        val apiNames = listOf("hp", "attack", "defense", "special-attack", "special-defense", "speed")

        // When
        val types = apiNames.map { it.toStatType() }

        // Then
        assertEquals(StatType.entries.toList(), types)
    }

    @Test
    fun `GIVEN a stat the app does not model, WHEN mapped, THEN returns null`() {
        // Given
        val apiName = "accuracy"

        // When
        val type = apiName.toStatType()

        // Then
        assertNull(type)
    }
}
