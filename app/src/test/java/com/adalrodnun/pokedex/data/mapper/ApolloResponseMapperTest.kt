package com.adalrodnun.pokedex.data.mapper

import com.adalrodnun.pokedex.data.remote.graphql.PokemonListQuery
import com.adalrodnun.pokedex.data.remote.graphql.type.Pokemon_bool_exp
import com.adalrodnun.pokedex.domain.model.DomainError
import com.adalrodnun.pokedex.domain.model.DomainResult
import com.apollographql.apollo.api.ApolloResponse
import com.apollographql.apollo.api.Error
import com.apollographql.apollo.exception.ApolloNetworkException
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.UUID

class ApolloResponseMapperTest {

    private val query = PokemonListQuery(limit = 20, offset = 0, criteria = Pokemon_bool_exp())

    @Test
    fun `GIVEN a response with data, WHEN converted, THEN returns Success with the transformed data`() {
        // Given
        val response = response().data(validData()).build()

        // When
        val result = response.toDomainResult { it.pokemon.size }

        // Then
        assertEquals(DomainResult.Success(1), result)
    }

    @Test
    fun `GIVEN a response with an exception, WHEN converted, THEN returns the mapped DomainError`() {
        // Given
        val response = response().exception(ApolloNetworkException("Failed to connect")).build()

        // When
        val result = response.toDomainResult { it }

        // Then
        assertEquals(DomainResult.Error(DomainError.Network), result)
    }

    @Test
    fun `GIVEN a response with GraphQL errors, WHEN converted, THEN returns Server error even if there is data`() {
        // Given
        val response = response()
            .data(validData())
            .errors(listOf(Error.Builder(message = "field 'foo' not found").build()))
            .build()

        // When
        val result = response.toDomainResult { it }

        // Then
        assertEquals(DomainResult.Error(DomainError.Server), result)
    }

    @Test
    fun `GIVEN a response without data, WHEN converted, THEN returns Unknown error`() {
        // Given
        val response = response().build()

        // When
        val result = response.toDomainResult { it }

        // Then
        assertEquals(DomainResult.Error(DomainError.Unknown), result)
    }

    @Test
    fun `GIVEN a transform that returns null, WHEN converted, THEN returns Unknown error`() {
        // Given: e.g. the list mapper returns null when the aggregate count is missing
        val response = response().data(validData()).build()

        // When
        val result = response.toDomainResult<PokemonListQuery.Data, Int> { null }

        // Then
        assertEquals(DomainResult.Error(DomainError.Unknown), result)
    }

    private fun response() = ApolloResponse.Builder(operation = query, requestUuid = UUID.randomUUID())

    private fun validData() = PokemonListQuery.Data(
        pokemon_aggregate = PokemonListQuery.Pokemon_aggregate(
            aggregate = PokemonListQuery.Aggregate(count = 1025),
        ),
        pokemon = listOf(
            PokemonListQuery.Pokemon(id = 1, pokemon_species_id = 1, pokemonspecy = null, pokemontypes = emptyList()),
        ),
    )
}
