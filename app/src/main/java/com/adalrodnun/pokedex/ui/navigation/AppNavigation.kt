package com.adalrodnun.pokedex.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.dropUnlessResumed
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
                onPokemonClick = dropUnlessResumedWith { pokemonId: Int ->
                    navController.navigate(RoutingNames.PokemonDetailRoute(pokemonId))
                },
            )
        }
        composable<RoutingNames.PokemonDetailRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<RoutingNames.PokemonDetailRoute>()

            PokemonDetailScreen(
                pokemonId = route.pokemonId,
                onBack = dropUnlessResumed { navController.navigateUp() },
            )
        }
    }
}
