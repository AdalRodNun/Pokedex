package com.adalrodnun.pokedex.ui.pokemonlist

import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.testing.asSnapshot
import com.adalrodnun.pokedex.domain.model.PokemonListItem
import com.adalrodnun.pokedex.domain.model.PokemonType
import com.adalrodnun.pokedex.domain.usecase.GetPokemonListUseCase
import com.adalrodnun.pokedex.testutil.MainDispatcherRule
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PokemonListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val getPokemonList = mockk<GetPokemonListUseCase>()

    @Test
    fun `GIVEN the use case returns pokemon, WHEN the list is collected, THEN exposes them in order`() = runTest {
        // Given
        val pokemon = listOf(pokemon(id = 1, name = "bulbasaur"), pokemon(id = 4, name = "charmander"))
        every { getPokemonList() } returns flowOf(completePagingData(pokemon))
        val viewModel = PokemonListViewModel(getPokemonList)

        // When
        val items = viewModel.pokemonList.asSnapshot()

        // Then
        assertEquals(pokemon, items)
    }

    private fun completePagingData(items: List<PokemonListItem>) = PagingData.from(
        data = items,
        sourceLoadStates = LoadStates(
            refresh = LoadState.NotLoading(endOfPaginationReached = true),
            prepend = LoadState.NotLoading(endOfPaginationReached = true),
            append = LoadState.NotLoading(endOfPaginationReached = true),
        ),
    )

    private fun pokemon(id: Int, name: String) = PokemonListItem(
        id = id,
        name = name,
        imageUrl = "",
        types = listOf(PokemonType.NORMAL),
    )
}
