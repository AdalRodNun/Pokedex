package com.adalrodnun.pokedex.data.mapper

import com.adalrodnun.pokedex.data.remote.graphql.PokemonListQuery
import com.adalrodnun.pokedex.domain.model.PokemonListItem
import com.adalrodnun.pokedex.domain.model.PokemonListResult
import com.adalrodnun.pokedex.util.Constants.POKEMON_IMAGE_BASE_URL

/**
 * Returns null when the total count is missing: defaulting it to 0 would make the
 * list think it reached the end and silently stop paginating.
 */
internal fun PokemonListQuery.Data.toDomain(): PokemonListResult? {
    val totalCount = pokemon_aggregate.aggregate?.count ?: return null
    return PokemonListResult(
        pokemonList = pokemon.map { it.toDomain() },
        totalCount = totalCount
    )
}

internal fun PokemonListQuery.Pokemon.toDomain() = PokemonListItem(
    id = id,
    name = name,
    imageUrl = "$POKEMON_IMAGE_BASE_URL$id.png",
    types = pokemontypes.mapNotNull { it.type?.name?.toPokemonType() }
)
