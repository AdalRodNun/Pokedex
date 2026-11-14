package com.adalrodnun.pokedex.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.adalrodnun.pokedex.ui.pokemondetail.PokemonDetailScreen
import com.adalrodnun.pokedex.ui.pokemonlist.PokemonListScreen

@Composable
fun AppNavigation(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = RoutingNames.PokemonListRoute,
        modifier = Modifier.background(MaterialTheme.colorScheme.background),
        enterTransition = { NavTransitions.enter },
        exitTransition = { NavTransitions.exit },
        popEnterTransition = { NavTransitions.popEnter },
        popExitTransition = { NavTransitions.popExit },
        predictivePopEnterTransition = { NavTransitions.popEnter },
        predictivePopExitTransition = { NavTransitions.popExit },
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
        composable<RoutingNames.PokemonDetailRoute> {
            // The ViewModel reads the route arguments from its SavedStateHandle.
            PokemonDetailScreen(onBack = { navController.navigateUp() })
        }
    }
}
