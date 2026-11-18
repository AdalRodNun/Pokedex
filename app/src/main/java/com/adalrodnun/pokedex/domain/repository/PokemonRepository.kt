package com.adalrodnun.pokedex.domain.repository

import androidx.paging.PagingData
import com.adalrodnun.pokedex.domain.model.PokemonDetail
import com.adalrodnun.pokedex.domain.model.DomainResult
import com.adalrodnun.pokedex.domain.model.PokemonListItem
import kotlinx.coroutines.flow.Flow

interface PokemonRepository {
    fun getPokemonList(): Flow<PagingData<PokemonListItem>>

    suspend fun getPokemonInfo(pokemonName: String): DomainResult<PokemonDetail>
}
