package com.adalrodnun.pokedex.ui.pokemondetail

import com.adalrodnun.pokedex.domain.model.DomainError
import com.adalrodnun.pokedex.domain.model.PokemonDetail

/** Starts loading: the detail is requested as soon as the screen opens. */
data class PokemonDetailUiState(
    val pokemon: PokemonDetail? = null,
    val isLoading: Boolean = true,
    val error: DomainError? = null,
)
