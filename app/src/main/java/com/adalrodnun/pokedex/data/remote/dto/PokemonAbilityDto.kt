package com.adalrodnun.pokedex.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PokemonAbilityDto(
    @SerializedName("is_hidden")
    val isHidden: Boolean,
    val slot: Int,
    val ability: NamedApiResourceDto
)
