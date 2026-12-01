package com.adalrodnun.pokedex.data.mapper

import com.adalrodnun.pokedex.data.remote.graphql.PokemonDetailQuery
import com.adalrodnun.pokedex.domain.model.DomainError
import com.adalrodnun.pokedex.domain.model.DomainResult
import com.adalrodnun.pokedex.domain.model.PokemonAbility
import com.adalrodnun.pokedex.domain.model.PokemonDetail
import com.adalrodnun.pokedex.domain.model.PokemonStat
import com.adalrodnun.pokedex.domain.model.PokemonType
import com.adalrodnun.pokedex.domain.model.StatType
import com.adalrodnun.pokedex.util.Constants.POKEMON_IMAGE_BASE_URL
import com.apollographql.apollo.api.ApolloResponse
import com.apollographql.apollo.api.Error
import com.apollographql.apollo.exception.ApolloNetworkException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.UUID

class PokemonDetailMapperTest {

    @Test
    fun `GIVEN a complete pokemon, WHEN mapped, THEN maps all fields and converts units`() {
        // Given: PokeAPI sends height in decimeters and weight in hectograms
        val pokemon = PokemonDetailQuery.Pokemon(
            id = 133,
            pokemon_species_id = 133,
            pokemonspecy = species("Eevee"),
            height = 3,
            weight = 65,
            pokemontypes = types("normal"),
            pokemonabilities = listOf(
                ability(name = "Run Away", isHidden = false),
                ability(name = "Anticipation", isHidden = true),
            ),
            pokemonstats = listOf(stat(name = "hp", base = 55), stat(name = "speed", base = 55)),
        )

        // When
        val detail = pokemon.toDomain()

        // Then
        assertEquals(
            PokemonDetail(
                id = 133,
                pokedexNumber = 133,
                name = "Eevee",
                imageUrl = "${POKEMON_IMAGE_BASE_URL}133.png",
                types = listOf(PokemonType.NORMAL),
                heightInMeters = 0.3,
                weightInKilograms = 6.5,
                abilities = listOf(
                    PokemonAbility(name = "Run Away", isHidden = false),
                    PokemonAbility(name = "Anticipation", isHidden = true),
                ),
                stats = listOf(
                    PokemonStat(type = StatType.HP, baseValue = 55),
                    PokemonStat(type = StatType.SPEED, baseValue = 55),
                ),
            ),
            detail,
        )
    }

    @Test
    fun `GIVEN an alternate form, WHEN mapped, THEN keeps its own id and takes the pokedex number from its species`() {
        // Given: Alolan Vulpix has its own id (10103) but belongs to species #37
        val pokemon = pokemon(id = 10103, speciesId = 37)

        // When
        val detail = pokemon.toDomain()

        // Then
        assertEquals(10103, detail?.id)
        assertEquals(37, detail?.pokedexNumber)
        assertEquals("${POKEMON_IMAGE_BASE_URL}10103.png", detail?.imageUrl)
    }

    @Test
    fun `GIVEN a pokemon without species id, WHEN mapped, THEN the pokedex number falls back to its id`() {
        // Given
        val pokemon = pokemon(id = 25, speciesId = null)

        // When
        val detail = pokemon.toDomain()

        // Then
        assertEquals(25, detail?.pokedexNumber)
    }

    @Test
    fun `GIVEN a pokemon without species, WHEN mapped, THEN the name is empty`() {
        // Given
        val pokemon = pokemon(pokemonspecy = null)

        // When
        val detail = pokemon.toDomain()

        // Then
        assertEquals("", detail?.name)
    }

    @Test
    fun `GIVEN a species without an english name, WHEN mapped, THEN the name is empty`() {
        // Given
        val pokemon = pokemon(pokemonspecy = species())

        // When
        val detail = pokemon.toDomain()

        // Then
        assertEquals("", detail?.name)
    }

    @Test
    fun `GIVEN a missing height, WHEN mapped, THEN returns null instead of a zero height`() {
        // Given
        val pokemon = pokemon(height = null)

        // When
        val detail = pokemon.toDomain()

        // Then
        assertNull(detail)
    }

    @Test
    fun `GIVEN a missing weight, WHEN mapped, THEN returns null instead of a zero weight`() {
        // Given
        val pokemon = pokemon(weight = null)

        // When
        val detail = pokemon.toDomain()

        // Then
        assertNull(detail)
    }

    @Test
    fun `GIVEN types ordered by slot, WHEN mapped, THEN keeps that order and ignores unknown or null types`() {
        // Given: the query orders pokemontypes by slot; the mapper must not reorder them
        val pokemon = pokemon(
            pokemontypes = types("fire", "stellar") +
                PokemonDetailQuery.Pokemontype(type = null) +
                types("flying"),
        )

        // When
        val detail = pokemon.toDomain()

        // Then
        requireNotNull(detail)
        assertEquals(listOf(PokemonType.FIRE, PokemonType.FLYING), detail.types)
    }

    @Test
    fun `GIVEN an ability without name, WHEN mapped, THEN it is ignored`() {
        // Given
        val pokemon = pokemon(
            pokemonabilities = listOf(
                PokemonDetailQuery.Pokemonability(is_hidden = false, ability = null),
                ability(name = "Blaze", isHidden = false),
            ),
        )

        // When
        val detail = pokemon.toDomain()

        // Then
        requireNotNull(detail)
        assertEquals(listOf(PokemonAbility(name = "Blaze", isHidden = false)), detail.abilities)
    }

    @Test
    fun `GIVEN an ability without an english name, WHEN mapped, THEN it is ignored`() {
        // Given
        val pokemon = pokemon(
            pokemonabilities = listOf(
                PokemonDetailQuery.Pokemonability(
                    is_hidden = true,
                    ability = PokemonDetailQuery.Ability(abilitynames = emptyList()),
                ),
                ability(name = "Blaze", isHidden = false),
            ),
        )

        // When
        val detail = pokemon.toDomain()

        // Then
        requireNotNull(detail)
        assertEquals(listOf(PokemonAbility(name = "Blaze", isHidden = false)), detail.abilities)
    }

    @Test
    fun `GIVEN unknown or null stats, WHEN mapped, THEN they are ignored`() {
        // Given
        val pokemon = pokemon(
            pokemonstats = listOf(
                stat(name = "accuracy", base = 100),
                PokemonDetailQuery.Pokemonstat(base_stat = 10, stat = null),
                stat(name = "special-attack", base = 65),
            ),
        )

        // When
        val detail = pokemon.toDomain()

        // Then
        requireNotNull(detail)
        assertEquals(listOf(PokemonStat(type = StatType.SPECIAL_ATTACK, baseValue = 65)), detail.stats)
    }

    @Test
    fun `GIVEN a response with one pokemon, WHEN converted, THEN returns Success with the mapped detail`() {
        // Given
        val pokemon = pokemon()
        val response = response().data(PokemonDetailQuery.Data(pokemon = listOf(pokemon))).build()

        // When
        val result = response.toPokemonDetailResult()

        // Then
        assertEquals(DomainResult.Success(requireNotNull(pokemon.toDomain())), result)
    }

    @Test
    fun `GIVEN a valid response with no pokemon, WHEN converted, THEN returns NotFound`() {
        // Given: the id doesn't exist
        val response = response().data(PokemonDetailQuery.Data(pokemon = emptyList())).build()

        // When
        val result = response.toPokemonDetailResult()

        // Then
        assertEquals(DomainResult.Error(DomainError.NotFound), result)
    }

    @Test
    fun `GIVEN a pokemon with incomplete data, WHEN converted, THEN returns Unknown`() {
        // Given
        val response = response().data(PokemonDetailQuery.Data(pokemon = listOf(pokemon(height = null)))).build()

        // When
        val result = response.toPokemonDetailResult()

        // Then
        assertEquals(DomainResult.Error(DomainError.Unknown), result)
    }

    @Test
    fun `GIVEN GraphQL errors and no pokemon, WHEN converted, THEN returns Server instead of NotFound`() {
        // Given: an empty list next to errors means the query failed, not that the id doesn't exist
        val response = response()
            .data(PokemonDetailQuery.Data(pokemon = emptyList()))
            .errors(listOf(Error.Builder(message = "field 'foo' not found").build()))
            .build()

        // When
        val result = response.toPokemonDetailResult()

        // Then
        assertEquals(DomainResult.Error(DomainError.Server), result)
    }

    @Test
    fun `GIVEN a network failure, WHEN converted, THEN returns Network`() {
        // Given
        val response = response().exception(ApolloNetworkException("Failed to connect")).build()

        // When
        val result = response.toPokemonDetailResult()

        // Then
        assertEquals(DomainResult.Error(DomainError.Network), result)
    }

    private fun response() = ApolloResponse.Builder(
        operation = PokemonDetailQuery(id = 1),
        requestUuid = UUID.randomUUID(),
    )

    private fun pokemon(
        id: Int = 1,
        speciesId: Int? = id,
        pokemonspecy: PokemonDetailQuery.Pokemonspecy? = species("Bulbasaur"),
        height: Int? = 7,
        weight: Int? = 69,
        pokemontypes: List<PokemonDetailQuery.Pokemontype> = types("grass"),
        pokemonabilities: List<PokemonDetailQuery.Pokemonability> = emptyList(),
        pokemonstats: List<PokemonDetailQuery.Pokemonstat> = emptyList(),
    ) = PokemonDetailQuery.Pokemon(
        id = id,
        pokemon_species_id = speciesId,
        pokemonspecy = pokemonspecy,
        height = height,
        weight = weight,
        pokemontypes = pokemontypes,
        pokemonabilities = pokemonabilities,
        pokemonstats = pokemonstats,
    )

    private fun species(vararg names: String) = PokemonDetailQuery.Pokemonspecy(
        pokemonspeciesnames = names.map { PokemonDetailQuery.Pokemonspeciesname(name = it) },
    )

    private fun types(vararg names: String) = names.map {
        PokemonDetailQuery.Pokemontype(type = PokemonDetailQuery.Type(name = it))
    }

    private fun ability(name: String, isHidden: Boolean) = PokemonDetailQuery.Pokemonability(
        is_hidden = isHidden,
        ability = PokemonDetailQuery.Ability(
            abilitynames = listOf(PokemonDetailQuery.Abilityname(name = name)),
        ),
    )

    private fun stat(name: String, base: Int) = PokemonDetailQuery.Pokemonstat(
        base_stat = base,
        stat = PokemonDetailQuery.Stat(name = name),
    )
}
