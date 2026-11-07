package com.adalrodnun.pokedex.data.mapper

import com.adalrodnun.pokedex.domain.model.PokemonType
import com.adalrodnun.pokedex.domain.model.StatType

/** "fire" -> FIRE. Unknown API types (e.g. "stellar", "unknown") map to null. */
internal fun String.toPokemonType(): PokemonType? =
    PokemonType.entries.firstOrNull { it.name.equals(this, ignoreCase = true) }

/** "special-attack" -> SPECIAL_ATTACK. Unknown stats map to null. */
internal fun String.toStatType(): StatType? =
    StatType.entries.firstOrNull { it.name.equals(replace('-', '_'), ignoreCase = true) }
