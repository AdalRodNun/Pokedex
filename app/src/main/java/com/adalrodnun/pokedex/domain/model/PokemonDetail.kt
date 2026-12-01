package com.adalrodnun.pokedex.domain.model

data class PokemonDetail(
    val id: Int,
    val pokedexNumber: Int,
    val name: String,
    val imageUrl: String,
    val types: List<PokemonType>,
    val heightInMeters: Double,
    val weightInKilograms: Double,
    val abilities: List<PokemonAbility>,
    val stats: List<PokemonStat>,
)
