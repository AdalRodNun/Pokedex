package com.adalrodnun.pokedex.data.mapper

import com.adalrodnun.pokedex.data.remote.dto.NamedApiResourceDto
import com.adalrodnun.pokedex.data.remote.dto.PokemonListDto
import com.adalrodnun.pokedex.domain.model.PokemonListItem
import com.adalrodnun.pokedex.domain.model.PokemonListResult
import com.adalrodnun.pokedex.util.Constants.POKEMON_IMAGE_BASE_URL

fun PokemonListDto.toDomain(): PokemonListResult {
    val pokemonList = results.map { it.toDomain() }
    return PokemonListResult(
        pokemonList = pokemonList,
        totalCount = count
    )
}

fun NamedApiResourceDto.toDomain(): PokemonListItem {
    val id = url.trimEnd('/').substringAfterLast('/').toInt()
    return PokemonListItem(
        id = id,
        name = name,
        imageUrl = "$POKEMON_IMAGE_BASE_URL$id.png"
    )
}
