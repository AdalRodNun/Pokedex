package com.adalrodnun.pokedex.domain.model

data class PokemonListItem(
    val id: Int,
    val name: String,
    val imageUrl: String,
    val types: List<PokemonType>,
    val generation: Generation?,
)

/**
 * [id] identifies the generation (1 = Generation I); [name] is the display name, already formatted.
 */
data class Generation(
    val id: Int,
    val name: String,
)
