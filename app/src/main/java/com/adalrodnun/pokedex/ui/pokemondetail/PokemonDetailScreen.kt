package com.adalrodnun.pokedex.ui.pokemondetail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
fun PokemonDetailScreen(pokemonName: String?){
    val pokemonName = remember {
        pokemonName
    }
}