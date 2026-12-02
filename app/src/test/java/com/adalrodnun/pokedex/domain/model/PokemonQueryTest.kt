package com.adalrodnun.pokedex.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class PokemonQueryTest {

    @Test
    fun `GIVEN empty text, WHEN converted, THEN browses`() {
        // Given
        val text = ""

        // When
        val query = PokemonQuery.browseOrSearch(text)

        // Then
        assertEquals(PokemonQuery.Browse, query)
    }

    @Test
    fun `GIVEN only spaces, WHEN converted, THEN browses`() {
        // Given
        val text = "   "

        // When
        val query = PokemonQuery.browseOrSearch(text)

        // Then
        assertEquals(PokemonQuery.Browse, query)
    }

    @Test
    fun `GIVEN text with surrounding spaces, WHEN converted, THEN searches the trimmed text`() {
        // Given
        val text = "  mr mime "

        // When
        val query = PokemonQuery.browseOrSearch(text)

        // Then
        assertEquals(PokemonQuery.Search("mr mime"), query)
    }
}
