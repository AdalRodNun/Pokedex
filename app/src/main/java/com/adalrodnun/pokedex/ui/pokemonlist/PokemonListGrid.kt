package com.adalrodnun.pokedex.ui.pokemonlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import com.adalrodnun.pokedex.R
import com.adalrodnun.pokedex.domain.model.DomainError
import com.adalrodnun.pokedex.domain.model.DomainException
import com.adalrodnun.pokedex.ui.common.ErrorState
import com.adalrodnun.pokedex.ui.common.toDomainErrorOrUnknown
import com.adalrodnun.pokedex.ui.preview.PokemonPreviewContainer
import com.adalrodnun.pokedex.ui.preview.previewPokemonList
import com.adalrodnun.pokedex.ui.preview.rememberPreviewPagingItems

@Composable
fun PokemonListGrid(
    pokemonList: LazyPagingItems<PokemonListUiItem>,
    onPokemonClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
) {
    LazyVerticalGrid(
        modifier = modifier,
        contentPadding = contentPadding,
        columns = GridCells.Adaptive(110.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(
            count = pokemonList.itemCount,
            key = pokemonList.itemKey { item ->
                when (item) {
                    is PokemonListUiItem.Pokemon -> item.pokemon.id
                    is PokemonListUiItem.Header -> "generation-${item.generation.id}"
                }
            },
            span = { index ->
                if (pokemonList.peek(index) is PokemonListUiItem.Header) GridItemSpan(maxLineSpan) else GridItemSpan(1)
            },
            contentType = pokemonList.itemContentType { item ->
                when (item) {
                    is PokemonListUiItem.Pokemon -> "pokemon"
                    is PokemonListUiItem.Header -> "generation_header"
                }
            },
        ) { index ->
            when (val item = pokemonList[index] ?: return@items) {
                is PokemonListUiItem.Header -> GenerationHeader(
                    name = item.generation.name.ifBlank {
                        stringResource(R.string.generation_fallback, item.generation.id)
                    }
                )
                is PokemonListUiItem.Pokemon -> PokemonCard(
                    pokemonItem = item.pokemon,
                    onClick = { onPokemonClick(item.pokemon.id) }
                )
            }
        }

        when (val append = pokemonList.loadState.append) {
            is LoadState.Loading -> {
                item(
                    span = { GridItemSpan(maxLineSpan) },
                    contentType = "append_loading"
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }

            is LoadState.Error -> {
                item(
                    span = { GridItemSpan(maxLineSpan) },
                    contentType = "append_error"
                ) {
                    ErrorState(
                        modifier = Modifier.fillMaxWidth(),
                        error = append.error.toDomainErrorOrUnknown(),
                        onRetry = { pokemonList.retry() },
                    )
                }
            }

            is LoadState.NotLoading -> Unit
        }
    }
}

@PreviewLightDark
@Composable
fun PokemonListGridPreview() {
    PokemonPreviewContainer {
        PokemonListGrid(
            pokemonList = rememberPreviewPagingItems(items = previewPokemonList),
            onPokemonClick = {},
        )
    }
}

@PreviewLightDark
@Composable
fun PokemonListGridAppendLoadingPreview() {
    PokemonPreviewContainer {
        PokemonListGrid(
            pokemonList = rememberPreviewPagingItems(
                items = previewPokemonList,
                append = LoadState.Loading,
            ),
            onPokemonClick = {},
        )
    }
}

@PreviewLightDark
@Composable
fun PokemonListGridAppendErrorPreview() {
    PokemonPreviewContainer {
        PokemonListGrid(
            pokemonList = rememberPreviewPagingItems(
                items = previewPokemonList,
                append = LoadState.Error(DomainException(DomainError.Network)),
            ),
            onPokemonClick = {},
        )
    }
}
