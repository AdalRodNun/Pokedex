package com.adalrodnun.pokedex.data.mapper

import com.adalrodnun.pokedex.data.remote.dto.PokemonAbilityDto
import com.adalrodnun.pokedex.data.remote.dto.PokemonDto
import com.adalrodnun.pokedex.data.remote.dto.PokemonStatDto
import com.adalrodnun.pokedex.domain.model.PokemonAbility
import com.adalrodnun.pokedex.domain.model.PokemonDetail
import com.adalrodnun.pokedex.domain.model.PokemonStat
import com.adalrodnun.pokedex.domain.model.PokemonType
import com.adalrodnun.pokedex.domain.model.StatType
import com.adalrodnun.pokedex.util.Constants.POKEMON_IMAGE_BASE_URL

// PokeAPI returns height in decimeters and weight in hectograms.
private const val DECIMETERS_PER_METER = 10.0
private const val HECTOGRAMS_PER_KILOGRAM = 10.0

fun PokemonDto.toDomain(): PokemonDetail = PokemonDetail(
    id = id,
    name = name,
    imageUrl = sprites.other?.officialArtwork?.frontDefault
        ?: sprites.frontDefault
        ?: "$POKEMON_IMAGE_BASE_URL$id.png",
    types = types.sortedBy { it.slot }.mapNotNull { it.type.name.toPokemonType() },
    heightInMeters = height / DECIMETERS_PER_METER,
    weightInKilograms = weight / HECTOGRAMS_PER_KILOGRAM,
    abilities = abilities.sortedBy { it.slot }.map { it.toDomain() },
    stats = stats.mapNotNull { it.toDomain() },
)

fun PokemonAbilityDto.toDomain(): PokemonAbility = PokemonAbility(
    name = ability.name,
    isHidden = isHidden,
)

/** Returns null for stats the domain does not model, so new API stats don't crash the app. */
fun PokemonStatDto.toDomain(): PokemonStat? {
    val type = stat.name.toStatType() ?: return null
    return PokemonStat(type = type, baseValue = baseStat)
}

/** "fire" -> FIRE. Unknown API types (e.g. "stellar", "unknown") map to null. */
internal fun String.toPokemonType(): PokemonType? =
    PokemonType.entries.firstOrNull { it.name.equals(this, ignoreCase = true) }

/** "special-attack" -> SPECIAL_ATTACK. Unknown stats map to null. */
internal fun String.toStatType(): StatType? =
    StatType.entries.firstOrNull { it.name.equals(replace('-', '_'), ignoreCase = true) }
