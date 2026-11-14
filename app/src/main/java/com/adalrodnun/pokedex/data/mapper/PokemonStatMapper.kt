package com.adalrodnun.pokedex.data.mapper

import com.adalrodnun.pokedex.domain.model.StatType

/** "special-attack" -> SPECIAL_ATTACK. Stats the app doesn't model (e.g. "accuracy") map to null. */
internal fun String.toStatType(): StatType? {
    val normalized = replace('-', '_')
    return StatType.entries.firstOrNull { it.name.equals(normalized, ignoreCase = true) }
}
