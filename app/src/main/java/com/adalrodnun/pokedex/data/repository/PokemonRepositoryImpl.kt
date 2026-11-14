package com.adalrodnun.pokedex.data.repository

import com.adalrodnun.pokedex.data.mapper.toDomain
import com.adalrodnun.pokedex.data.mapper.toDomainResult
import com.adalrodnun.pokedex.data.remote.graphql.PokemonDetailQuery
import com.adalrodnun.pokedex.data.remote.graphql.PokemonListQuery
import com.adalrodnun.pokedex.domain.model.DomainError
import com.adalrodnun.pokedex.domain.model.PokemonDetail
import com.adalrodnun.pokedex.domain.model.PokemonListResult
import com.adalrodnun.pokedex.domain.model.DomainResult
import com.adalrodnun.pokedex.domain.repository.PokemonRepository
import com.apollographql.apollo.ApolloClient
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class PokemonRepositoryImpl @Inject constructor(
    private val apolloClient: ApolloClient
): PokemonRepository {

    override suspend fun getPokemonList(limit: Int, offset: Int): DomainResult<PokemonListResult> {
        return apolloClient.query(PokemonListQuery(limit, offset)).execute().toDomainResult { it.toDomain() }
    }

    override suspend fun getPokemonInfo(pokemonName: String): DomainResult<PokemonDetail> {
        val response = apolloClient.query(PokemonDetailQuery(pokemonName)).execute()
        // A valid response with no match means the name doesn't exist, not a server failure.
        if (response.exception == null && !response.hasErrors() && response.data?.pokemon?.isEmpty() == true) {
            return DomainResult.Error(DomainError.NotFound)
        }
        return response.toDomainResult { it.pokemon.firstOrNull()?.toDomain() }
    }
}
