package com.adalrodnun.pokedex.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PokemonSpritesOtherDto(
    @SerializedName("official-artwork")
    val officialArtwork: PokemonOfficialArtworkDto?
)
