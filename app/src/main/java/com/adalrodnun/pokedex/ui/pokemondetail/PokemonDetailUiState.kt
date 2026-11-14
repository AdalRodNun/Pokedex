package com.adalrodnun.pokedex.ui.pokemondetail

import com.adalrodnun.pokedex.domain.model.DomainError
import com.adalrodnun.pokedex.domain.model.PokemonDetail

data class PokemonDetailUiState(
    val pokemon: PokemonDetail? = null,
    val isLoading: Boolean = true,
    val error: DomainError? = null,
)
