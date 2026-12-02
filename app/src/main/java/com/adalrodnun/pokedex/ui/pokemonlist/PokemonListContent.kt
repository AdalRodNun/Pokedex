package com.adalrodnun.pokedex.ui.pokemonlist

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import com.adalrodnun.pokedex.R
import com.adalrodnun.pokedex.domain.model.DomainError
import com.adalrodnun.pokedex.domain.model.DomainException
import com.adalrodnun.pokedex.ui.common.ErrorState
import com.adalrodnun.pokedex.ui.common.toDomainErrorOrUnknown
import com.adalrodnun.pokedex.ui.preview.PokemonPreviewContainer
import com.adalrodnun.pokedex.ui.preview.previewPokemonList
import com.adalrodnun.pokedex.ui.preview.rememberPreviewPagingItems

@Composable
fun PokemonListContent(
    uiState: PokemonListUiState,
    searchState: TextFieldState,
    pokemonList: LazyPagingItems<PokemonListUiItem>,
    onEvent: (PokemonListEvent) -> Unit,
    onPokemonClick: (Int) -> Unit,
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            PokemonListTopBar(searchState = searchState)
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .consumeWindowInsets(paddingValues)
                .imePadding(),
            contentAlignment = Alignment.Center,
        ) {
            when (val refresh = pokemonList.loadState.refresh) {
                is LoadState.Loading -> CircularProgressIndicator(
                    modifier = Modifier.padding(paddingValues),
                )

                is LoadState.NotLoading if pokemonList.itemCount == 0 && pokemonList.loadState.append.endOfPaginationReached -> Text(
                    modifier = Modifier.padding(paddingValues),
                    text = stringResource(R.string.search_no_results),
                    style = MaterialTheme.typography.bodyLarge,
                )

                is LoadState.Error -> ErrorState(
                    modifier = Modifier
                        .padding(paddingValues)
                        .padding(horizontal = 16.dp),
                    error = refresh.error.toDomainErrorOrUnknown(),
                    onRetry = { pokemonList.retry() },
                )

                is LoadState.NotLoading -> PokemonListGrid(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = paddingValues + PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    pokemonList = pokemonList,
                    onPokemonClick = onPokemonClick,
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun PokemonListContentPreview() {
    PokemonPreviewContainer {
        PokemonListContent(
            uiState = PokemonListUiState(),
            searchState = rememberTextFieldState(),
            pokemonList = rememberPreviewPagingItems(items = previewPokemonList),
            onEvent = {},
            onPokemonClick = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun PokemonListContentLoadingPreview() {
    PokemonPreviewContainer {
        PokemonListContent(
            uiState = PokemonListUiState(),
            searchState = rememberTextFieldState(),
            pokemonList = rememberPreviewPagingItems(refresh = LoadState.Loading),
            onEvent = {},
            onPokemonClick = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun PokemonListContentErrorPreview() {
    PokemonPreviewContainer {
        PokemonListContent(
            uiState = PokemonListUiState(),
            searchState = rememberTextFieldState(),
            pokemonList = rememberPreviewPagingItems(
                refresh = LoadState.Error(DomainException(DomainError.Network)),
            ),
            onEvent = {},
            onPokemonClick = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun PokemonListContentNoResultsPreview() {
    PokemonPreviewContainer {
        PokemonListContent(
            uiState = PokemonListUiState(),
            searchState = rememberTextFieldState("Agumon"),
            pokemonList = rememberPreviewPagingItems(
                items = emptyList(),
                refresh = LoadState.NotLoading(endOfPaginationReached = true),
                append = LoadState.NotLoading(endOfPaginationReached = true),
            ),
            onEvent = {},
            onPokemonClick = {},
        )
    }
}