package com.adalrodnun.pokedex.ui.common

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.adalrodnun.pokedex.R
import com.adalrodnun.pokedex.domain.model.PokemonType

@StringRes
fun PokemonType.toLabelRes(): Int = when (this) {
    PokemonType.NORMAL -> R.string.type_normal
    PokemonType.FIRE -> R.string.type_fire
    PokemonType.WATER -> R.string.type_water
    PokemonType.ELECTRIC -> R.string.type_electric
    PokemonType.GRASS -> R.string.type_grass
    PokemonType.ICE -> R.string.type_ice
    PokemonType.FIGHTING -> R.string.type_fighting
    PokemonType.POISON -> R.string.type_poison
    PokemonType.GROUND -> R.string.type_ground
    PokemonType.FLYING -> R.string.type_flying
    PokemonType.PSYCHIC -> R.string.type_psychic
    PokemonType.BUG -> R.string.type_bug
    PokemonType.ROCK -> R.string.type_rock
    PokemonType.GHOST -> R.string.type_ghost
    PokemonType.DRAGON -> R.string.type_dragon
    PokemonType.DARK -> R.string.type_dark
    PokemonType.STEEL -> R.string.type_steel
    PokemonType.FAIRY -> R.string.type_fairy
}

@DrawableRes
fun PokemonType.toIconRes(): Int = when (this) {
    PokemonType.NORMAL -> R.drawable.ic_type_normal
    PokemonType.FIRE -> R.drawable.ic_type_fire
    PokemonType.WATER -> R.drawable.ic_type_water
    PokemonType.ELECTRIC -> R.drawable.ic_type_electric
    PokemonType.GRASS -> R.drawable.ic_type_grass
    PokemonType.ICE -> R.drawable.ic_type_ice
    PokemonType.FIGHTING -> R.drawable.ic_type_fighting
    PokemonType.POISON -> R.drawable.ic_type_poison
    PokemonType.GROUND -> R.drawable.ic_type_ground
    PokemonType.FLYING -> R.drawable.ic_type_flying
    PokemonType.PSYCHIC -> R.drawable.ic_type_psychic
    PokemonType.BUG -> R.drawable.ic_type_bug
    PokemonType.ROCK -> R.drawable.ic_type_rock
    PokemonType.GHOST -> R.drawable.ic_type_ghost
    PokemonType.DRAGON -> R.drawable.ic_type_dragon
    PokemonType.DARK -> R.drawable.ic_type_dark
    PokemonType.STEEL -> R.drawable.ic_type_steel
    PokemonType.FAIRY -> R.drawable.ic_type_fairy
}
