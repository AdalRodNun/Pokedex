package com.adalrodnun.pokedex.ui.navigation

import kotlinx.serialization.Serializable

sealed interface RoutingNames {
    @Serializable
    data object PokemonListRoute : RoutingNames

    @Serializable
    data class PokemonDetailRoute(val pokemonId: Int) : RoutingNames
}
