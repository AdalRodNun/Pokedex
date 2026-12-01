package com.adalrodnun.pokedex.ui.pokemonlist

import androidx.paging.PagingData
import androidx.paging.insertSeparators
import androidx.paging.map
import com.adalrodnun.pokedex.domain.model.Generation
import com.adalrodnun.pokedex.domain.model.PokemonListItem

sealed interface PokemonListUiItem {
    data class Pokemon(val pokemon: PokemonListItem) : PokemonListUiItem
    data class Header(val generation: Generation) : PokemonListUiItem
}

fun PagingData<PokemonListItem>.withGenerationHeaders(): PagingData<PokemonListUiItem> =
    map { PokemonListUiItem.Pokemon(it) }
        .insertSeparators { before, after ->
            val generation = after?.pokemon?.generation
            if (generation != null && before?.pokemon?.generation?.id != generation.id) {
                PokemonListUiItem.Header(generation)
            } else {
                null
            }
        }
