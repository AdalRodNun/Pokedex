package com.adalrodnun.pokedex.ui.pokemonlist

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.adalrodnun.pokedex.ui.navigation.RoutingNames

@Composable
fun PokemonListScreen(
    navController: NavController,
    viewModel: PokemonListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.navigationEvent.collect { pokemonName ->
            navController.navigate(RoutingNames.PokemonDetailRoute(pokemonName))
        }
    }

    PokemonListContent(
        uiState = uiState,
        onEvent = viewModel::onEvent
    )
}
