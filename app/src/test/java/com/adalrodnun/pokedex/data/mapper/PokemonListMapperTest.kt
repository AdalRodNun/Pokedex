package com.adalrodnun.pokedex.data.mapper

import com.adalrodnun.pokedex.data.remote.graphql.PokemonListQuery
import com.adalrodnun.pokedex.domain.model.Generation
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
        val pokemon = pokemon(
            id = 1,
            name = "Bulbasaur",
            "grass",
            "poison",
            generation = generation(id = 1, "Generation I"),
        )

        // When
        val item = pokemon.toDomain()

        // Then
        assertEquals(
            PokemonListItem(
                id = 1,
                name = "Bulbasaur",
                imageUrl = "${POKEMON_IMAGE_BASE_URL}1.png",
                types = listOf(PokemonType.GRASS, PokemonType.POISON),
                generation = Generation(id = 1, name = "Generation I"),
            ),
            item,
        )
    }

    @Test
    fun `GIVEN a species without generation, WHEN mapped, THEN the generation is null`() {
        // Given
        val pokemon = pokemon(id = 1, name = "Bulbasaur", "grass", generation = null)

        // When
        val item = pokemon.toDomain()

        // Then
        assertNull(item.generation)
    }

    @Test
    fun `GIVEN a generation without an english name, WHEN mapped, THEN keeps the id with an empty name`() {
        // Given: the id is enough to tell generations apart, even without a display name.
        val pokemon = pokemon(id = 1, name = "Bulbasaur", "grass", generation = generation(id = 1))

        // When
        val item = pokemon.toDomain()

        // Then
        assertEquals(Generation(id = 1, name = ""), item.generation)
    }

    @Test
    fun `GIVEN a pokemon without species, WHEN mapped, THEN the name is empty`() {
        // Given
        val pokemon = PokemonListQuery.Pokemon(id = 1, pokemonspecy = null, pokemontypes = emptyList())

        // When
        val item = pokemon.toDomain()

        // Then
        assertEquals("", item.name)
    }

    @Test
    fun `GIVEN a species without an english name, WHEN mapped, THEN the name is empty`() {
        // Given
        val pokemon = PokemonListQuery.Pokemon(id = 1, pokemonspecy = species(), pokemontypes = emptyList())

        // When
        val item = pokemon.toDomain()

        // Then
        assertEquals("", item.name)
    }

    @Test
    fun `GIVEN types ordered by slot, WHEN mapped, THEN keeps that order`() {
        // Given: the query orders pokemontypes by slot; the mapper must not reorder them.
        val pokemon = pokemon(id = 6, name = "Charizard", "fire", "flying")

        // When
        val item = pokemon.toDomain()

        // Then
        assertEquals(listOf(PokemonType.FIRE, PokemonType.FLYING), item.types)
    }

    @Test
    fun `GIVEN an unknown type, WHEN mapped, THEN it is ignored`() {
        // Given
        val pokemon = pokemon(id = 1, name = "Test", "stellar", "water")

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
            pokemonspecy = species("Test"),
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
                pokemon(id = 1, name = "Bulbasaur", "grass", "poison"),
                pokemon(id = 4, name = "Charmander", "fire"),
            ),
        )

        // When
        val result = data.toDomain()

        // Then
        assertEquals(1025, result.totalCount)
        assertEquals(listOf("Bulbasaur", "Charmander"), result.pokemonList.map { it.name })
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
            pokemon = listOf(pokemon(id = 1, name = "Bulbasaur", "grass")),
        )

        // When
        val result = data.toDomain()

        // Then
        assertEquals(listOf("Bulbasaur"), result.pokemonList.map { it.name })
        assertNull(result.totalCount)
    }

    private fun pokemon(
        id: Int,
        name: String,
        vararg types: String,
        generation: PokemonListQuery.Generation? = null,
    ) = PokemonListQuery.Pokemon(
        id = id,
        pokemonspecy = species(name, generation = generation),
        pokemontypes = types.map { PokemonListQuery.Pokemontype(type = PokemonListQuery.Type(name = it)) },
    )

    private fun species(vararg names: String, generation: PokemonListQuery.Generation? = null) =
        PokemonListQuery.Pokemonspecy(
            pokemonspeciesnames = names.map { PokemonListQuery.Pokemonspeciesname(name = it) },
            generation = generation,
        )

    private fun generation(id: Int, vararg names: String) = PokemonListQuery.Generation(
        id = id,
        generationnames = names.map { PokemonListQuery.Generationname(name = it) },
    )

    private fun data(count: Int, pokemon: List<PokemonListQuery.Pokemon>) = PokemonListQuery.Data(
        pokemon_aggregate = PokemonListQuery.Pokemon_aggregate(
            aggregate = PokemonListQuery.Aggregate(count = count),
        ),
        pokemon = pokemon,
    )
}
