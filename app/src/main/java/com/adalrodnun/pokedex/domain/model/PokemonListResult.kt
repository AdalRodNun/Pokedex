package com.adalrodnun.pokedex.domain.model

data class PokemonListResult(
    val pokemonList: List<PokemonListItem>,
    val totalCount: Int?
)
