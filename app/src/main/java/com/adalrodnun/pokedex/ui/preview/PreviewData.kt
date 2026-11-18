package com.adalrodnun.pokedex.ui.preview

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.adalrodnun.pokedex.domain.model.PokemonListItem
import com.adalrodnun.pokedex.domain.model.PokemonType
import kotlinx.coroutines.flow.flowOf

val previewPokemonList = List(8) { index ->
    PokemonListItem(index + 1, "Eevee", "", listOf(PokemonType.NORMAL))
}

@Composable
fun <T : Any> rememberPreviewPagingItems(
    items: List<T> = emptyList(),
    refresh: LoadState = LoadState.NotLoading(endOfPaginationReached = false),
    append: LoadState = LoadState.NotLoading(endOfPaginationReached = false),
): LazyPagingItems<T> {
    val pagingData = remember(items, refresh, append) {
        flowOf(
            PagingData.from(
                data = items,
                sourceLoadStates = LoadStates(
                    refresh = refresh,
                    prepend = LoadState.NotLoading(endOfPaginationReached = true),
                    append = append,
                ),
            )
        )
    }
    return pagingData.collectAsLazyPagingItems()
}
