package com.adalrodnun.pokedex.domain.repository

import com.adalrodnun.pokedex.domain.model.PokemonDetail
import com.adalrodnun.pokedex.domain.model.PokemonListResult
import com.adalrodnun.pokedex.domain.model.Resource

interface PokemonRepository {
    suspend fun getPokemonList(limit: Int, offset: Int): Resource<PokemonListResult>

    suspend fun getPokemonInfo(pokemonName: String): Resource<PokemonDetail>
}
