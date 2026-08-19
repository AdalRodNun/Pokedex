package com.adalrodnun.pokedex.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PokemonStatDto(
    val stat: NamedApiResourceDto,
    val effort: Int,
    @SerializedName("base_stat")
    val baseStat: Int
)
