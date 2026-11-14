package com.adalrodnun.pokedex.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally

private const val DURATION_MS = 300

internal object NavTransitions {

    val enter: EnterTransition =
        slideInHorizontally(tween(DURATION_MS)) { it } + fadeIn(tween(DURATION_MS))
    val exit: ExitTransition =
        slideOutHorizontally(tween(DURATION_MS)) { -it / 4 } + fadeOut(tween(DURATION_MS))

    val popEnter: EnterTransition =
        slideInHorizontally(tween(DURATION_MS)) { -it / 4 } + fadeIn(tween(DURATION_MS))
    val popExit: ExitTransition =
        slideOutHorizontally(tween(DURATION_MS)) { it } + fadeOut(tween(DURATION_MS))
}
