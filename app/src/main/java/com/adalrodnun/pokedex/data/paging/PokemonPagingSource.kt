package com.adalrodnun.pokedex.data.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.adalrodnun.pokedex.domain.model.DomainException
import com.adalrodnun.pokedex.domain.model.DomainResult
import com.adalrodnun.pokedex.domain.model.PokemonListItem
import com.adalrodnun.pokedex.domain.model.PokemonListResult

internal class PokemonPagingSource(
    private val fetchPage: suspend (limit: Int, offset: Int) -> DomainResult<PokemonListResult>
) : PagingSource<Int, PokemonListItem>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, PokemonListItem> {
        val offset = params.key ?: 0
        val limit = params.loadSize

        return when (val result = fetchPage(limit, offset)) {
            is DomainResult.Success -> {
                val items = result.data.pokemonList
                val nextOffset = offset + items.size
                val total = result.data.totalCount
                val reachedEnd = items.size < limit || (total != null && nextOffset >= total)
                LoadResult.Page(
                    data = items,
                    prevKey = null,
                    nextKey = if (reachedEnd) null else nextOffset
                )
            }
            is DomainResult.Error -> LoadResult.Error(DomainException(result.error))
        }
    }

    override fun getRefreshKey(state: PagingState<Int, PokemonListItem>): Int? = null
}