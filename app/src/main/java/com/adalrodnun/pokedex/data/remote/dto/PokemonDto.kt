package com.adalrodnun.pokedex.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PokemonDto(
    val id: Int,
    val name: String,
    val height: Int,
    val weight: Int,
    @SerializedName("base_experience")
    val baseExperience: Int,
    val types: List<PokemonTypeDto>,
    val abilities: List<PokemonAbilityDto>,
    val stats: List<PokemonStatDto>,
    val sprites: PokemonSpritesDto
)
