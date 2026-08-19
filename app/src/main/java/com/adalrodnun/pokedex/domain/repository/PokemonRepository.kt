package com.adalrodnun.pokedex.domain.repository

import com.adalrodnun.pokedex.data.remote.dto.PokemonDto
import com.adalrodnun.pokedex.domain.model.PokemonListResult
import com.adalrodnun.pokedex.util.Resource

interface PokemonRepository {
    suspend fun getPokemonList(limit: Int, offset: Int): Resource<PokemonListResult>

    suspend fun getPokemonInfo(pokemonName: String): Resource<PokemonDto>
}
