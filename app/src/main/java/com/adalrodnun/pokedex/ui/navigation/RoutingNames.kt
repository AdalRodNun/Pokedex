package com.adalrodnun.pokedex.ui.navigation

import kotlinx.serialization.Serializable

sealed class RoutingNames {
    @Serializable
    object PokemonListRoute : RoutingNames()

    @Serializable
    data class PokemonDetailRoute(val pokemonName: String?) : RoutingNames()
}
