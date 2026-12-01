package com.adalrodnun.pokedex.ui.pokemonlist

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonListContent(
    uiState: PokemonListUiState,
    pokemonList: LazyPagingItems<PokemonListItem>,
    onEvent: (PokemonListEvent) -> Unit,
    onPokemonClick: (Int) -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Image(
                        modifier = Modifier.height(100.dp),
                        painter = painterResource(id = R.drawable.pokemon_logo),
                        contentDescription = stringResource(R.string.pokemon_logo),
                    )
                },
                expandedHeight = 100.dp,
                colors = TopAppBarDefaults.topAppBarColors(
                    scrolledContainerColor = MaterialTheme.colorScheme.surface,
                ),
                scrollBehavior = scrollBehavior,
            )
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .consumeWindowInsets(paddingValues),
            contentAlignment = Alignment.Center,
        ) {
            val refresh = pokemonList.loadState.refresh
            val isEmpty = pokemonList.itemCount == 0

            LaunchedEffect(isEmpty) {
                if (isEmpty) scrollBehavior.state.heightOffset = 0f
            }

            when (refresh) {
                is LoadState.Loading if isEmpty -> CircularProgressIndicator(
                    modifier = Modifier.padding(paddingValues),
                )

                is LoadState.NotLoading if isEmpty -> {}
                is LoadState.Error if isEmpty -> ErrorState(
                    modifier = Modifier
                        .padding(paddingValues)
                        .padding(horizontal = 16.dp),
                    error = refresh.error.toDomainErrorOrUnknown(),
                    onRetry = { pokemonList.retry() },
                )

                else -> PokemonListGrid(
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
