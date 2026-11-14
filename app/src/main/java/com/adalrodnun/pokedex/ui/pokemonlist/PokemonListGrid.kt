package com.adalrodnun.pokedex.ui.pokemonlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.adalrodnun.pokedex.domain.model.PokemonListItem
import com.adalrodnun.pokedex.domain.model.PokemonType
import com.adalrodnun.pokedex.ui.preview.PokemonPreviewContainer

@Composable
fun PokemonListGrid(
    uiState: PokemonListUiState,
    onEvent: (PokemonListEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val gridState = rememberLazyGridState()

    LazyVerticalGrid(
        modifier = modifier,
        state = gridState,
        columns = GridCells.Adaptive(100.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(uiState.pokemonList, key = {it.id}) { pokemon ->
            PokemonCard(
                pokemonItem = pokemon,
                onClick = { onEvent(PokemonListEvent.PokemonClicked(pokemon.name)) }
            )
        }
    }

    val shouldLoadMore by remember(uiState.pokemonList.size) {
        derivedStateOf {
            val lastVisibleIndex = gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisibleIndex >= uiState.pokemonList.size - 6
        }
    }

    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore && !uiState.endReached) {
            onEvent(PokemonListEvent.LoadMore)
        }
    }
}

@PreviewLightDark
@Composable
fun PokemonListGridPreview() {
    PokemonPreviewContainer {
        PokemonListGrid(
            uiState = PokemonListUiState(
                // Ids must be unique: the grid uses them as item keys.
                pokemonList = List(8) { index ->
                    PokemonListItem(index + 1, "Eevee", "", listOf(PokemonType.NORMAL))
                }
            ),
            onEvent = {},
            modifier = Modifier
        )
    }
}