package com.adalrodnun.pokedex.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PokemonSpritesDto(
    @SerializedName("front_default")
    val frontDefault: String?,
    val other: PokemonSpritesOtherDto?
)
