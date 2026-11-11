package com.adalrodnun.pokedex.data.mapper

import com.adalrodnun.pokedex.domain.model.PokemonType

/** "fire" -> FIRE. Unknown API types (e.g. "stellar", "unknown") map to null. */
internal fun String.toPokemonType(): PokemonType? =
    PokemonType.entries.firstOrNull { it.name.equals(this, ignoreCase = true) }
