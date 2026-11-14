package com.adalrodnun.pokedex.ui.theme

import androidx.compose.ui.graphics.Color
import com.adalrodnun.pokedex.domain.model.PokemonType

val NormalType = Color(0xFFA8A878)
val FireType = Color(0xFFF08030)
val WaterType = Color(0xFF6890F0)
val ElectricType = Color(0xFFF8D030)
val GrassType = Color(0xFF78C850)
val IceType = Color(0xFF98D8D8)
val FightingType = Color(0xFFC03028)
val PoisonType = Color(0xFFA040A0)
val GroundType = Color(0xFFE0C068)
val FlyingType = Color(0xFFA890F0)
val PsychicType = Color(0xFFF85888)
val BugType = Color(0xFFA8B820)
val RockType = Color(0xFFB8A038)
val GhostType = Color(0xFF705898)
val DragonType = Color(0xFF7038F8)
val DarkType = Color(0xFF705848)
val SteelType = Color(0xFFB8B8D0)
val FairyType = Color(0xFFEE99AC)

fun PokemonType.toColor(): Color = when (this) {
    PokemonType.NORMAL -> NormalType
    PokemonType.FIRE -> FireType
    PokemonType.WATER -> WaterType
    PokemonType.ELECTRIC -> ElectricType
    PokemonType.GRASS -> GrassType
    PokemonType.ICE -> IceType
    PokemonType.FIGHTING -> FightingType
    PokemonType.POISON -> PoisonType
    PokemonType.GROUND -> GroundType
    PokemonType.FLYING -> FlyingType
    PokemonType.PSYCHIC -> PsychicType
    PokemonType.BUG -> BugType
    PokemonType.ROCK -> RockType
    PokemonType.GHOST -> GhostType
    PokemonType.DRAGON -> DragonType
    PokemonType.DARK -> DarkType
    PokemonType.STEEL -> SteelType
    PokemonType.FAIRY -> FairyType
}
