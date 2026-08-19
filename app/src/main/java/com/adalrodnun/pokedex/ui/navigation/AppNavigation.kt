package com.adalrodnun.pokedex.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.adalrodnun.pokedex.DetailsScreen
import com.adalrodnun.pokedex.ui.pokemonlist.PokemonListScreen

@Composable
fun AppNavigation(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = RoutingNames.PokemonListRoute
    ) {
        composable<RoutingNames.PokemonListRoute> {
            PokemonListScreen(navController)
        }
        composable<RoutingNames.PokemonDetailRoute>{
            val args = it.toRoute<RoutingNames.PokemonDetailRoute>()
            DetailsScreen(args.pokemonName)
        }
    }
}
