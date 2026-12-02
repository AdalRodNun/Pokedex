package com.adalrodnun.pokedex.data.mapper

internal const val POKEMON_IMAGE_BASE_URL =
    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/"

/** Official artwork by `id`: each form has its own image (Alolan Vulpix is 10103, not 37). */
internal fun pokemonImageUrl(id: Int) = "$POKEMON_IMAGE_BASE_URL$id.png"
