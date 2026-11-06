package com.adalrodnun.pokedex.domain.model

data class PokemonStat(
    val type: StatType,
    val baseValue: Int,
)

enum class StatType {
    HP,
    ATTACK,
    DEFENSE,
    SPECIAL_ATTACK,
    SPECIAL_DEFENSE,
    SPEED,
}
