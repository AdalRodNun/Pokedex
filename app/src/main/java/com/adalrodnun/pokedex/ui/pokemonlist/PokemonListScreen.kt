package com.adalrodnun.pokedex.ui.pokemonlist

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems

@Composable
fun PokemonListScreen(
    onPokemonClick: (String) -> Unit,
    viewModel: PokemonListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val pokemonList = viewModel.pokemonList.collectAsLazyPagingItems()

    LaunchedEffect(Unit) {
        viewModel.navigationEvent.collect { pokemonName ->
            onPokemonClick(pokemonName)
        }
    }

    PokemonListContent(
        uiState = uiState,
        pokemonList = pokemonList,
        onEvent = viewModel::onEvent
    )
}
