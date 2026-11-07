package com.adalrodnun.pokedex.data.mapper

import com.adalrodnun.pokedex.domain.model.PokemonType
import com.adalrodnun.pokedex.domain.model.StatType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PokemonTypeMapperTest {

    @Test
    fun `maps api type names ignoring case`() {
        assertEquals(PokemonType.FIRE, "fire".toPokemonType())
        assertEquals(PokemonType.FIRE, "FIRE".toPokemonType())
    }

    @Test
    fun `unknown type names map to null`() {
        assertNull("stellar".toPokemonType())
        assertNull("shadow".toPokemonType())
    }

    @Test
    fun `maps hyphenated stat names`() {
        assertEquals(StatType.HP, "hp".toStatType())
        assertEquals(StatType.SPECIAL_ATTACK, "special-attack".toStatType())
        assertEquals(StatType.SPECIAL_DEFENSE, "special-defense".toStatType())
    }

    @Test
    fun `unknown stat names map to null`() {
        assertNull("accuracy".toStatType())
        assertNull("evasion".toStatType())
    }
}
