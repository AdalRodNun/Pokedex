package com.adalrodnun.pokedex.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.adalrodnun.pokedex.ui.pokemondetail.PokemonDetailScreen
import com.adalrodnun.pokedex.ui.pokemonlist.PokemonListScreen

@Composable
fun AppNavigation(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = RoutingNames.PokemonListRoute
    ) {
        composable<RoutingNames.PokemonListRoute> {
            PokemonListScreen(
                onPokemonClick = { pokemonName ->
                    navController.navigate(
                        RoutingNames.PokemonDetailRoute(pokemonName)
                    )
                }
            )
        }
        composable<RoutingNames.PokemonDetailRoute>{
            val args = it.toRoute<RoutingNames.PokemonDetailRoute>()
            PokemonDetailScreen(args.pokemonName)
        }
    }
}
