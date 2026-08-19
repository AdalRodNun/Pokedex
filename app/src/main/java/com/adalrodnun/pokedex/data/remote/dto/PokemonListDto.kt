package com.adalrodnun.pokedex.data.remote.dto

data class PokemonListDto(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<NamedApiResourceDto>
)
