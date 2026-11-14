package com.adalrodnun.pokedex.data.mapper

import com.adalrodnun.pokedex.data.remote.graphql.PokemonDetailQuery
import com.adalrodnun.pokedex.domain.model.DomainError
import com.adalrodnun.pokedex.domain.model.DomainResult
import com.adalrodnun.pokedex.domain.model.PokemonAbility
import com.adalrodnun.pokedex.domain.model.PokemonDetail
import com.adalrodnun.pokedex.domain.model.PokemonStat
import com.adalrodnun.pokedex.util.Constants.POKEMON_IMAGE_BASE_URL
import com.apollographql.apollo.api.ApolloResponse
import timber.log.Timber

/** PokeAPI measures height in decimeters and weight in hectograms. */
private const val DECI_PER_UNIT = 10.0

/**
 * Returns null when height or weight is missing: showing 0 m / 0 kg would be a
 * misleading value, so it's reported as incomplete data instead.
 */
internal fun ApolloResponse<PokemonDetailQuery.Data>.toPokemonDetailResult(): DomainResult<PokemonDetail> {
    return when (val result = toDomainResult { it.pokemon }) {
        is DomainResult.Error -> result
        is DomainResult.Success -> {
            val pokemon = result.data.firstOrNull() ?: return DomainResult.Error(DomainError.NotFound)
            pokemon.toDomain()?.let { DomainResult.Success(it) } ?: run {
                Timber.e("${operation.name()} returned incomplete data")
                DomainResult.Error(DomainError.Unknown)
            }
        }
    }
}

internal fun PokemonDetailQuery.Pokemon.toDomain(): PokemonDetail? {
    val height = height ?: return null
    val weight = weight ?: return null
    return PokemonDetail(
        id = id,
        name = name,
        imageUrl = "$POKEMON_IMAGE_BASE_URL$id.png",
        types = pokemontypes.mapNotNull { it.type?.name?.toPokemonType() },
        heightInMeters = height / DECI_PER_UNIT,
        weightInKilograms = weight / DECI_PER_UNIT,
        abilities = pokemonabilities.mapNotNull { it.toDomain() },
        stats = pokemonstats.mapNotNull { it.toDomain() },
    )
}

private fun PokemonDetailQuery.Pokemonability.toDomain(): PokemonAbility? {
    val name = ability?.name ?: return null
    return PokemonAbility(name = name, isHidden = is_hidden)
}

private fun PokemonDetailQuery.Pokemonstat.toDomain(): PokemonStat? {
    val type = stat?.name?.toStatType() ?: return null
    return PokemonStat(type = type, baseValue = base_stat)
}
