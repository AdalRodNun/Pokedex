package com.adalrodnun.pokedex.domain.usecase

import com.adalrodnun.pokedex.domain.model.DomainResult
import com.adalrodnun.pokedex.domain.model.PokemonDetail
import com.adalrodnun.pokedex.domain.repository.PokemonRepository
import javax.inject.Inject

class GetPokemonDetailUseCase @Inject constructor(
    private val repository: PokemonRepository,
) {
    suspend operator fun invoke(pokemonId: Int): DomainResult<PokemonDetail> =
        repository.getPokemonDetail(pokemonId)
}
