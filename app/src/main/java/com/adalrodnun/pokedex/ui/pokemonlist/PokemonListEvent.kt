package com.adalrodnun.pokedex.ui.pokemonlist

sealed interface PokemonListEvent {
    data object LoadMore : PokemonListEvent
    data class PokemonClicked(val pokemonName: String) : PokemonListEvent
}
