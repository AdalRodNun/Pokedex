package com.adalrodnun.pokedex.ui.pokemondetail

sealed interface PokemonDetailEvent {
    data object Retry : PokemonDetailEvent
}
