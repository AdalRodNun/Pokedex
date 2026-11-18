package com.adalrodnun.pokedex.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.adalrodnun.pokedex.data.mapper.toDomain
import com.adalrodnun.pokedex.data.mapper.toDomainResult
import com.adalrodnun.pokedex.data.mapper.toPokemonDetailResult
import com.adalrodnun.pokedex.data.paging.PokemonPagingSource
import com.adalrodnun.pokedex.data.remote.graphql.PokemonDetailQuery
import com.adalrodnun.pokedex.data.remote.graphql.PokemonListQuery
import com.adalrodnun.pokedex.domain.model.PokemonDetail
import com.adalrodnun.pokedex.domain.model.PokemonListResult
import com.adalrodnun.pokedex.domain.model.DomainResult
import com.adalrodnun.pokedex.domain.model.PokemonListItem
import com.adalrodnun.pokedex.domain.repository.PokemonRepository
import com.adalrodnun.pokedex.util.Constants.PAGE_SIZE
import com.apollographql.apollo.ApolloClient
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class PokemonRepositoryImpl @Inject constructor(
    private val apolloClient: ApolloClient
): PokemonRepository {

    override fun getPokemonList(): Flow<PagingData<PokemonListItem>> {
        return Pager(PagingConfig(pageSize = PAGE_SIZE, enablePlaceholders = false)) {
            PokemonPagingSource { limit, offset -> fetchPokemonPage(limit, offset) }
        }.flow
    }

    override suspend fun getPokemonInfo(pokemonName: String): DomainResult<PokemonDetail> =
        apolloClient.query(PokemonDetailQuery(pokemonName)).execute().toPokemonDetailResult()

    private suspend fun fetchPokemonPage(limit: Int, offset: Int): DomainResult<PokemonListResult> =
        apolloClient.query(PokemonListQuery(limit, offset)).execute().toDomainResult { it.toDomain() }
}
