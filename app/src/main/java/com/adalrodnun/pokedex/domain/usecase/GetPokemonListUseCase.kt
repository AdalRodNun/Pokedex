package com.adalrodnun.pokedex.domain.usecase

import androidx.paging.PagingData
import com.adalrodnun.pokedex.domain.model.PokemonListItem
import com.adalrodnun.pokedex.domain.model.PokemonQuery
import com.adalrodnun.pokedex.domain.repository.PokemonRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetPokemonListUseCase @Inject constructor(
    private val repository: PokemonRepository,
) {
    operator fun invoke(query: PokemonQuery): Flow<PagingData<PokemonListItem>> = repository.getPokemonList(query)
}
