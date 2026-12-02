package com.adalrodnun.pokedex.data.paging

import com.adalrodnun.pokedex.domain.model.PokemonListItem

/** One page from the API and the total it reports, to know when the list ends. */
internal data class PokemonListResult(
    val pokemonList: List<PokemonListItem>,
    val totalCount: Int?,
)
