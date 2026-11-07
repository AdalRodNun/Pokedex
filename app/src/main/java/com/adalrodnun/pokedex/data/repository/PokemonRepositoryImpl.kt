package com.adalrodnun.pokedex.data.repository

import com.adalrodnun.pokedex.data.mapper.toDomain
import com.adalrodnun.pokedex.data.mapper.toDomainError
import com.adalrodnun.pokedex.data.remote.graphql.PokemonListQuery
import com.adalrodnun.pokedex.domain.model.DomainError
import com.adalrodnun.pokedex.domain.model.PokemonDetail
import com.adalrodnun.pokedex.domain.model.PokemonListResult
import com.adalrodnun.pokedex.domain.model.Resource
import com.adalrodnun.pokedex.domain.repository.PokemonRepository
import com.apollographql.apollo.ApolloClient
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class PokemonRepositoryImpl @Inject constructor(
    private val apolloClient: ApolloClient
): PokemonRepository {

    override suspend fun getPokemonList(limit: Int, offset: Int): Resource<PokemonListResult> {
        val response = apolloClient.query(PokemonListQuery(limit, offset)).execute()
        val exception = response.exception

        return when {
            exception != null -> Resource.Error(exception.toDomainError())
            response.hasErrors() -> Resource.Error(DomainError.Server)
            else -> response.data?.toDomain()?.let { Resource.Success(it) }
                ?: Resource.Error(DomainError.Unknown)
        }
    }

    override suspend fun getPokemonInfo(pokemonName: String): Resource<PokemonDetail> {
       TODO()
    }
}
