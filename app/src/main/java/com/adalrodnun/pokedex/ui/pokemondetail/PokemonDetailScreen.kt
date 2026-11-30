package com.adalrodnun.pokedex.ui.pokemondetail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun PokemonDetailScreen(
    pokemonId: Int,
    onBack: () -> Unit,
    viewModel: PokemonDetailViewModel = hiltViewModel(
        creationCallback = { factory: PokemonDetailViewModel.Factory ->
            factory.create(pokemonId)
        }
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PokemonDetailContent(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        onBack = onBack,
    )
}
