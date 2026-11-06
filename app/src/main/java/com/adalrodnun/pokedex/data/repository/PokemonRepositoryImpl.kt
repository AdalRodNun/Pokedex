package com.adalrodnun.pokedex.data.repository

import com.adalrodnun.pokedex.data.mapper.toDomain
import com.adalrodnun.pokedex.data.remote.api.PokeApi
import com.adalrodnun.pokedex.domain.model.PokemonDetail
import com.adalrodnun.pokedex.domain.model.PokemonListResult
import com.adalrodnun.pokedex.domain.repository.PokemonRepository
import com.adalrodnun.pokedex.util.Resource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class PokemonRepositoryImpl @Inject constructor(
    private val api: PokeApi
): PokemonRepository {

    override suspend fun getPokemonList(limit: Int, offset: Int): Resource<PokemonListResult> {
        val response = try {
            api.getPokemonList(limit, offset)
        } catch (e: Exception) {
            return Resource.Error("An unknown error occurred. ${e.toString()}")
        }
        return Resource.Success(response.toDomain())
    }

    override suspend fun getPokemonInfo(pokemonName: String): Resource<PokemonDetail> {
        val response = try {
            api.getPokemonInfo(pokemonName)
        } catch (e: Exception) {
            return Resource.Error("An unknown error occurred. ${e.toString()}")
        }
        return Resource.Success(response.toDomain())
    }
}
