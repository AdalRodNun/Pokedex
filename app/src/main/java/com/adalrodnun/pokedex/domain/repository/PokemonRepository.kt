package com.adalrodnun.pokedex.domain.repository

import androidx.paging.PagingData
import com.adalrodnun.pokedex.domain.model.PokemonDetail
import com.adalrodnun.pokedex.domain.model.DomainResult
import com.adalrodnun.pokedex.domain.model.PokemonListItem
import com.adalrodnun.pokedex.domain.model.PokemonQuery
import kotlinx.coroutines.flow.Flow

interface PokemonRepository {
    fun getPokemonList(query: PokemonQuery): Flow<PagingData<PokemonListItem>>

    suspend fun getPokemonDetail(pokemonId: Int): DomainResult<PokemonDetail>
}
