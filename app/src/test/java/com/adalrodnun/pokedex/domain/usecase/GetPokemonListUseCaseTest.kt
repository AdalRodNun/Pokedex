package com.adalrodnun.pokedex.domain.usecase

import androidx.paging.PagingData
import com.adalrodnun.pokedex.domain.model.PokemonListItem
import com.adalrodnun.pokedex.domain.model.PokemonQuery
import com.adalrodnun.pokedex.domain.repository.PokemonRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertSame
import org.junit.Test

class GetPokemonListUseCaseTest {

    private val repository = mockk<PokemonRepository>()
    private val getPokemonList = GetPokemonListUseCase(repository)

    @Test
    fun `GIVEN the repository exposes a paged list, WHEN invoked with a query, THEN returns the flow for that query`() {
        // Given
        val query = PokemonQuery.Search("pika")
        val pagedList = flowOf(PagingData.empty<PokemonListItem>())
        every { repository.getPokemonList(query) } returns pagedList

        // When
        val result = getPokemonList(query)

        // Then
        assertSame(pagedList, result)
    }
}
