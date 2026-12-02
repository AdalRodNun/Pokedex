package com.adalrodnun.pokedex.domain.usecase

import com.adalrodnun.pokedex.domain.model.DomainError
import com.adalrodnun.pokedex.domain.model.DomainResult
import com.adalrodnun.pokedex.domain.model.PokemonDetail
import com.adalrodnun.pokedex.domain.model.PokemonType
import com.adalrodnun.pokedex.domain.repository.PokemonRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GetPokemonDetailUseCaseTest {

    private val repository = mockk<PokemonRepository>()
    private val getPokemonDetail = GetPokemonDetailUseCase(repository)

    @Test
    fun `GIVEN a pokemon id, WHEN invoked, THEN requests that pokemon from the repository`() = runTest {
        // Given
        coEvery { repository.getPokemonDetail(any()) } returns DomainResult.Success(eevee())

        // When
        getPokemonDetail(133)

        // Then
        coVerify(exactly = 1) { repository.getPokemonDetail(133) }
    }

    @Test
    fun `GIVEN the repository succeeds, WHEN invoked, THEN returns the pokemon`() = runTest {
        // Given
        coEvery { repository.getPokemonDetail(any()) } returns DomainResult.Success(eevee())

        // When
        val result = getPokemonDetail(133)

        // Then
        assertEquals(DomainResult.Success(eevee()), result)
    }

    @Test
    fun `GIVEN the repository fails, WHEN invoked, THEN returns the same error`() = runTest {
        // Given
        coEvery { repository.getPokemonDetail(any()) } returns DomainResult.Error(DomainError.NotFound)

        // When
        val result = getPokemonDetail(133)

        // Then
        assertEquals(DomainResult.Error(DomainError.NotFound), result)
    }

    private fun eevee() = PokemonDetail(
        id = 133,
        pokedexNumber = 133,
        name = "eevee",
        imageUrl = "",
        types = listOf(PokemonType.NORMAL),
        heightInMeters = 0.3,
        weightInKilograms = 6.5,
        abilities = emptyList(),
        stats = emptyList(),
    )
}
