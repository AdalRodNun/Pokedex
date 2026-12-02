package com.adalrodnun.pokedex.ui.pokemondetail

import com.adalrodnun.pokedex.domain.model.DomainError
import com.adalrodnun.pokedex.domain.model.PokemonDetail

sealed interface PokemonDetailUiState {
    data object Loading : PokemonDetailUiState
    data class Error(val error: DomainError) : PokemonDetailUiState
    data class Success(val pokemon: PokemonDetail) : PokemonDetailUiState
}
