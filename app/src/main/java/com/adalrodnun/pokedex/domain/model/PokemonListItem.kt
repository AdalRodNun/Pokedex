package com.adalrodnun.pokedex.domain.model

data class PokemonListItem(
    val id: Int,
    val name: String,
    val imageUrl: String,
    val types: List<PokemonType>,
    val generation: Int?,
)
