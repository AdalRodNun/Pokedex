package com.adalrodnun.pokedex.domain.model

/**
 * Which Pokémon the list shows. Browsing and searching are exclusive: a search ignores
 * the browse filters, so the invalid combination can't be built.
 */
sealed interface PokemonQuery {
    /** The whole Pokédex, in national order. Type and generation filters will live here. */
    data object Browse : PokemonQuery

    /** Pokémon whose English species name contains [name] (case-insensitive). */
    data class Search(val name: String) : PokemonQuery

    companion object {
        /** Blank text browses the whole Pokédex; anything else searches it, without surrounding spaces. */
        fun browseOrSearch(text: String): PokemonQuery = if (text.isBlank()) Browse else Search(text.trim())
    }
}
