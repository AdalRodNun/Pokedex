package com.adalrodnun.pokedex.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PokemonOfficialArtworkDto(
    @SerializedName("front_default")
    val frontDefault: String?
)
