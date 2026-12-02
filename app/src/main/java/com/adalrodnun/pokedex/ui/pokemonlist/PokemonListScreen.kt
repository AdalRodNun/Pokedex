package com.adalrodnun.pokedex.ui.pokemonlist

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems

@Composable
fun PokemonListScreen(
    onPokemonClick: (Int) -> Unit,
    viewModel: PokemonListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val pokemonList = viewModel.pokemonList.collectAsLazyPagingItems()

    PokemonListContent(
        uiState = uiState,
        searchState = viewModel.searchState,
        pokemonList = pokemonList,
        onEvent = viewModel::onEvent,
        onPokemonClick = onPokemonClick,
    )
}
