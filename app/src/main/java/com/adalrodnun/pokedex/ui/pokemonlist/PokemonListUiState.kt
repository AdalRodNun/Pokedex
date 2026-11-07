package com.adalrodnun.pokedex.ui.pokemonlist

import com.adalrodnun.pokedex.domain.model.DomainError
import com.adalrodnun.pokedex.domain.model.PokemonListItem

data class PokemonListUiState(
    val pokemonList: List<PokemonListItem> = emptyList(),
    val isLoading: Boolean = false,
    val endReached: Boolean = false,
    val error: DomainError? = null
)
