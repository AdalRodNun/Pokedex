package com.adalrodnun.pokedex.ui.pokemonlist

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import com.adalrodnun.pokedex.R
import com.adalrodnun.pokedex.domain.model.DomainError
import com.adalrodnun.pokedex.domain.model.DomainException
import com.adalrodnun.pokedex.domain.model.PokemonListItem
import com.adalrodnun.pokedex.ui.common.ErrorState
import com.adalrodnun.pokedex.ui.common.toDomainErrorOrUnknown
import com.adalrodnun.pokedex.ui.preview.PokemonPreviewContainer
import com.adalrodnun.pokedex.ui.preview.previewPokemonList
import com.adalrodnun.pokedex.ui.preview.rememberPreviewPagingItems

@Composable
fun PokemonListContent(
    uiState: PokemonListUiState,
    pokemonList: LazyPagingItems<PokemonListItem>,
    onEvent: (PokemonListEvent) -> Unit,
    onPokemonClick: (Int) -> Unit,
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        content = { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                horizontalAlignment = CenterHorizontally
            ) {
                Image(
                    modifier = Modifier.width(250.dp),
                    painter = painterResource(id = R.drawable.pokemon_logo),
                    contentDescription = "Pokemon logo"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    val refresh = pokemonList.loadState.refresh
                    val isEmpty = pokemonList.itemCount == 0

                    when (refresh) {
                        is LoadState.Loading if isEmpty -> CircularProgressIndicator()
                        is LoadState.NotLoading if isEmpty -> {}
                        is LoadState.Error if isEmpty -> ErrorState(
                            error = refresh.error.toDomainErrorOrUnknown(),
                            onRetry = { pokemonList.retry() },
                        )

                        else -> PokemonListGrid(
                            modifier = Modifier.fillMaxSize(),
                            pokemonList = pokemonList,
                            onPokemonClick = onPokemonClick,
                        )
                    }
                }
            }
        }
    )
}

@PreviewLightDark
@Composable
fun PokemonListContentPreview() {
    PokemonPreviewContainer {
        PokemonListContent(
            uiState = PokemonListUiState(),
            pokemonList = rememberPreviewPagingItems(items = previewPokemonList),
            onEvent = {},
            onPokemonClick = {},
        )
    }
}

@PreviewLightDark
@Composable
fun PokemonListContentLoadingPreview() {
    PokemonPreviewContainer {
        PokemonListContent(
            uiState = PokemonListUiState(),
            pokemonList = rememberPreviewPagingItems(refresh = LoadState.Loading),
            onEvent = {},
            onPokemonClick = {},
        )
    }
}

@PreviewLightDark
@Composable
fun PokemonListContentErrorPreview() {
    PokemonPreviewContainer {
        PokemonListContent(
            uiState = PokemonListUiState(),
            pokemonList = rememberPreviewPagingItems(
                refresh = LoadState.Error(DomainException(DomainError.Network)),
            ),
            onEvent = {},
            onPokemonClick = {},
        )
    }
}
