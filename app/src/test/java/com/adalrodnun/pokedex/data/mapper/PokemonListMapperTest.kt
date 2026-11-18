package com.adalrodnun.pokedex.data.mapper

import com.adalrodnun.pokedex.data.remote.graphql.PokemonListQuery
import com.adalrodnun.pokedex.domain.model.PokemonListItem
import com.adalrodnun.pokedex.domain.model.PokemonType
import com.adalrodnun.pokedex.util.Constants.POKEMON_IMAGE_BASE_URL
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PokemonListMapperTest {

    @Test
    fun `GIVEN a pokemon with two types, WHEN mapped, THEN maps all fields and builds image url from id`() {
        // Given
        val pokemon = pokemon(id = 1, name = "bulbasaur", "grass", "poison")

        // When
        val item = pokemon.toDomain()

        // Then
        assertEquals(
            PokemonListItem(
                id = 1,
                name = "bulbasaur",
                imageUrl = "${POKEMON_IMAGE_BASE_URL}1.png",
                types = listOf(PokemonType.GRASS, PokemonType.POISON),
            ),
            item,
        )
    }

    @Test
    fun `GIVEN types ordered by slot, WHEN mapped, THEN keeps that order`() {
        // Given: the query orders pokemontypes by slot; the mapper must not reorder them.
        val pokemon = pokemon(id = 6, name = "charizard", "fire", "flying")

        // When
        val item = pokemon.toDomain()

        // Then
        assertEquals(listOf(PokemonType.FIRE, PokemonType.FLYING), item.types)
    }

    @Test
    fun `GIVEN an unknown type, WHEN mapped, THEN it is ignored`() {
        // Given
        val pokemon = pokemon(id = 1, name = "test", "stellar", "water")

        // When
        val item = pokemon.toDomain()

        // Then
        assertEquals(listOf(PokemonType.WATER), item.types)
    }

    @Test
    fun `GIVEN a null type, WHEN mapped, THEN it is ignored`() {
        // Given
        val pokemon = PokemonListQuery.Pokemon(
            id = 1,
            name = "test",
            pokemontypes = listOf(
                PokemonListQuery.Pokemontype(type = null),
                PokemonListQuery.Pokemontype(type = PokemonListQuery.Type(name = "fire")),
            ),
        )

        // When
        val item = pokemon.toDomain()

        // Then
        assertEquals(listOf(PokemonType.FIRE), item.types)
    }

    @Test
    fun `GIVEN a page with pokemon and a total count, WHEN mapped, THEN maps the list and the count`() {
        // Given
        val data = data(
            count = 1025,
            pokemon = listOf(
                pokemon(id = 1, name = "bulbasaur", "grass", "poison"),
                pokemon(id = 4, name = "charmander", "fire"),
            ),
        )

        // When
        val result = data.toDomain()

        // Then
        assertEquals(1025, result.totalCount)
        assertEquals(listOf("bulbasaur", "charmander"), result.pokemonList.map { it.name })
    }

    @Test
    fun `GIVEN an empty page, WHEN mapped, THEN returns an empty list`() {
        // Given
        val data = data(count = 1025, pokemon = emptyList())

        // When
        val result = data.toDomain()

        // Then
        assertEquals(emptyList<PokemonListItem>(), result.pokemonList)
    }

    @Test
    fun `GIVEN a missing aggregate, WHEN mapped, THEN keeps the pokemon with a null total count`() {
        // Given
        val data = PokemonListQuery.Data(
            pokemon_aggregate = PokemonListQuery.Pokemon_aggregate(aggregate = null),
            pokemon = listOf(pokemon(id = 1, name = "bulbasaur", "grass")),
        )

        // When
        val result = data.toDomain()

        // Then
        assertEquals(listOf("bulbasaur"), result.pokemonList.map { it.name })
        assertNull(result.totalCount)
    }

    private fun pokemon(id: Int, name: String, vararg types: String) = PokemonListQuery.Pokemon(
        id = id,
        name = name,
        pokemontypes = types.map { PokemonListQuery.Pokemontype(type = PokemonListQuery.Type(name = it)) },
    )

    private fun data(count: Int, pokemon: List<PokemonListQuery.Pokemon>) = PokemonListQuery.Data(
        pokemon_aggregate = PokemonListQuery.Pokemon_aggregate(
            aggregate = PokemonListQuery.Aggregate(count = count),
        ),
        pokemon = pokemon,
    )
}
