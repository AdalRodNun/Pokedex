package com.adalrodnun.pokedex.ui.pokemonlist

import androidx.paging.PagingData
import androidx.paging.insertSeparators
import androidx.paging.map
import com.adalrodnun.pokedex.domain.model.PokemonListItem
import com.adalrodnun.pokedex.domain.model.PokemonQuery

sealed interface PokemonListUiItem {
    data class Pokemon(val pokemon: PokemonListItem) : PokemonListUiItem
    data class Header(val generation: Int) : PokemonListUiItem
}

/** Browsing groups the Pokédex by generation; search results are a flat list. */
fun PagingData<PokemonListItem>.toUiItems(query: PokemonQuery): PagingData<PokemonListUiItem> =
    when (query) {
        PokemonQuery.Browse -> withGenerationHeaders()
        is PokemonQuery.Search -> withoutHeaders()
    }

private fun PagingData<PokemonListItem>.withGenerationHeaders(): PagingData<PokemonListUiItem> =
    map { PokemonListUiItem.Pokemon(it) }
        .insertSeparators { before, after ->
            val generation = after?.pokemon?.generation
            if (generation != null && before?.pokemon?.generation != generation) {
                PokemonListUiItem.Header(generation)
            } else {
                null
            }
        }

private fun PagingData<PokemonListItem>.withoutHeaders(): PagingData<PokemonListUiItem> =
    map { PokemonListUiItem.Pokemon(it) }
