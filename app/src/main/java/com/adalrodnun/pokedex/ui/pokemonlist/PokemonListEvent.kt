package com.adalrodnun.pokedex.ui.pokemonlist

sealed interface PokemonListEvent {
    data class PokemonClicked(val pokemonId: Int) : PokemonListEvent
}
