package com.adalrodnun.pokedex.data.mapper

import com.adalrodnun.pokedex.data.paging.PokemonListResult
import com.adalrodnun.pokedex.data.remote.graphql.PokemonListQuery
import com.adalrodnun.pokedex.domain.model.PokemonListItem

internal fun PokemonListQuery.Data.toDomain() = PokemonListResult(
    pokemonList = pokemon.map { it.toDomain() },
    totalCount = pokemon_aggregate.aggregate?.count
)

internal fun PokemonListQuery.Pokemon.toDomain() = PokemonListItem(
    id = id,
    pokedexNumber = pokemon_species_id ?: id,
    name = pokemonspecy?.pokemonspeciesnames?.firstOrNull()?.name.orEmpty(),
    imageUrl = pokemonImageUrl(id),
    types = pokemontypes.mapNotNull { it.type?.name?.toPokemonType() },
    generation = pokemonspecy?.generation_id
)
