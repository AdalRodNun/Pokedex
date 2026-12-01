package com.adalrodnun.pokedex.data.mapper

import com.adalrodnun.pokedex.data.remote.graphql.PokemonListQuery
import com.adalrodnun.pokedex.domain.model.Generation
import com.adalrodnun.pokedex.domain.model.PokemonListItem
import com.adalrodnun.pokedex.domain.model.PokemonListResult
import com.adalrodnun.pokedex.util.Constants.POKEMON_IMAGE_BASE_URL

internal fun PokemonListQuery.Data.toDomain() = PokemonListResult(
    pokemonList = pokemon.map { it.toDomain() },
    totalCount = pokemon_aggregate.aggregate?.count
)

internal fun PokemonListQuery.Pokemon.toDomain() = PokemonListItem(
    id = id,
    name = pokemonspecy?.pokemonspeciesnames?.firstOrNull()?.name.orEmpty(),
    imageUrl = "$POKEMON_IMAGE_BASE_URL$id.png",
    types = pokemontypes.mapNotNull { it.type?.name?.toPokemonType() },
    generation = pokemonspecy?.generation?.toDomain()
)

internal fun PokemonListQuery.Generation.toDomain() = Generation(
    id = id,
    name = generationnames.firstOrNull()?.name.orEmpty()
)
