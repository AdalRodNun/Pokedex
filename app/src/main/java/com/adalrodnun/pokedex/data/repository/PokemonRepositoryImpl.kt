package com.adalrodnun.pokedex.data.repository

import com.adalrodnun.pokedex.data.mapper.toDomain
import com.adalrodnun.pokedex.data.remote.graphql.PokemonListQuery
import com.adalrodnun.pokedex.domain.model.PokemonDetail
import com.adalrodnun.pokedex.domain.model.PokemonListResult
import com.adalrodnun.pokedex.domain.repository.PokemonRepository
import com.adalrodnun.pokedex.util.Resource
import com.apollographql.apollo.ApolloClient
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class PokemonRepositoryImpl @Inject constructor(
    private val apolloClient: ApolloClient
): PokemonRepository {

    override suspend fun getPokemonList(limit: Int, offset: Int): Resource<PokemonListResult> {
        val response = apolloClient.query(PokemonListQuery(limit, offset)).execute()

        return when {
            response.exception != null -> Resource.Error("Network error: ${response.exception?.message}")
            response.hasErrors() -> Resource.Error("GraphQL error: ${response.errors?.firstOrNull()?.message}")
            else -> response.data?.toDomain()?.let { Resource.Success(it) }
                ?: Resource.Error("Missing data in Pokemon list response")
        }
    }

    override suspend fun getPokemonInfo(pokemonName: String): Resource<PokemonDetail> {
       TODO()
    }
}
