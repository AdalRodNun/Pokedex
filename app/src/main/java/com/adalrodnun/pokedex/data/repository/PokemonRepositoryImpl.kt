package com.adalrodnun.pokedex.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.adalrodnun.pokedex.data.mapper.toDomain
import com.adalrodnun.pokedex.data.mapper.toDomainResult
import com.adalrodnun.pokedex.data.mapper.toPokemonDetailResult
import com.adalrodnun.pokedex.data.mapper.toSearchCriteria
import com.adalrodnun.pokedex.data.paging.PokemonPagingSource
import com.adalrodnun.pokedex.data.remote.graphql.PokemonDetailQuery
import com.adalrodnun.pokedex.data.remote.graphql.PokemonListQuery
import com.adalrodnun.pokedex.data.remote.graphql.type.Pokemon_bool_exp
import com.adalrodnun.pokedex.domain.model.PokemonDetail
import com.adalrodnun.pokedex.domain.model.PokemonListResult
import com.adalrodnun.pokedex.domain.model.DomainResult
import com.adalrodnun.pokedex.domain.model.PokemonListItem
import com.adalrodnun.pokedex.domain.model.PokemonQuery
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

    override fun getPokemonList(query: PokemonQuery): Flow<PagingData<PokemonListItem>> {
        val criteria = query.toSearchCriteria()
        return Pager(PagingConfig(pageSize = PAGE_SIZE, enablePlaceholders = false)) {
            PokemonPagingSource { limit, offset -> fetchPokemonPage(limit, offset, criteria) }
        }.flow
    }

    override suspend fun getPokemonInfo(pokemonId: Int): DomainResult<PokemonDetail> =
        apolloClient.query(PokemonDetailQuery(pokemonId)).execute().toPokemonDetailResult()

    private suspend fun fetchPokemonPage(limit: Int, offset: Int, criteria: Pokemon_bool_exp): DomainResult<PokemonListResult> =
        apolloClient.query(PokemonListQuery(limit, offset, criteria)).execute().toDomainResult { it.toDomain() }
}
