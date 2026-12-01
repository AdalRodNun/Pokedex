package com.adalrodnun.pokedex.ui.pokemonlist

import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.testing.asPagingSourceFactory
import androidx.paging.testing.asSnapshot
import com.adalrodnun.pokedex.domain.model.Generation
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
    fun `GIVEN pokemon of one generation, WHEN the list is collected, THEN starts with its header and keeps the order`() = runTest {
        // Given
        val bulbasaur = pokemon(id = 1, generation = GEN_I)
        val charmander = pokemon(id = 4, generation = GEN_I)
        every { getPokemonList() } returns flowOf(completePagingData(listOf(bulbasaur, charmander)))
        val viewModel = PokemonListViewModel(getPokemonList)

        // When
        val items = viewModel.pokemonList.asSnapshot()

        // Then
        assertEquals(
            listOf(
                PokemonListUiItem.Header(GEN_I),
                PokemonListUiItem.Pokemon(bulbasaur),
                PokemonListUiItem.Pokemon(charmander),
            ),
            items,
        )
    }

    @Test
    fun `GIVEN pokemon of two generations, WHEN the list is collected, THEN inserts a header where the generation changes`() = runTest {
        // Given
        val mew = pokemon(id = 151, generation = GEN_I)
        val chikorita = pokemon(id = 152, generation = GEN_II)
        every { getPokemonList() } returns flowOf(completePagingData(listOf(mew, chikorita)))
        val viewModel = PokemonListViewModel(getPokemonList)

        // When
        val items = viewModel.pokemonList.asSnapshot()

        // Then
        assertEquals(
            listOf(
                PokemonListUiItem.Header(GEN_I),
                PokemonListUiItem.Pokemon(mew),
                PokemonListUiItem.Header(GEN_II),
                PokemonListUiItem.Pokemon(chikorita),
            ),
            items,
        )
    }

    @Test
    fun `GIVEN a generation change between two pages, WHEN the list is collected, THEN inserts one header between them`() = runTest {
        // Given: one pokemon per page, so Mew ends the first page and Chikorita starts the second.
        val mew = pokemon(id = 151, generation = GEN_I)
        val chikorita = pokemon(id = 152, generation = GEN_II)
        val pager = Pager(
            config = PagingConfig(pageSize = 1, initialLoadSize = 1, enablePlaceholders = false),
            pagingSourceFactory = listOf(mew, chikorita).asPagingSourceFactory(),
        )
        every { getPokemonList() } returns pager.flow
        val viewModel = PokemonListViewModel(getPokemonList)

        // When
        val items = viewModel.pokemonList.asSnapshot { appendScrollWhile { true } }

        // Then
        assertEquals(
            listOf(
                PokemonListUiItem.Header(GEN_I),
                PokemonListUiItem.Pokemon(mew),
                PokemonListUiItem.Header(GEN_II),
                PokemonListUiItem.Pokemon(chikorita),
            ),
            items,
        )
    }

    @Test
    fun `GIVEN pokemon without generation, WHEN the list is collected, THEN shows them without headers`() = runTest {
        // Given
        val bulbasaur = pokemon(id = 1, generation = null)
        val charmander = pokemon(id = 4, generation = null)
        every { getPokemonList() } returns flowOf(completePagingData(listOf(bulbasaur, charmander)))
        val viewModel = PokemonListViewModel(getPokemonList)

        // When
        val items = viewModel.pokemonList.asSnapshot()

        // Then
        assertEquals(
            listOf(PokemonListUiItem.Pokemon(bulbasaur), PokemonListUiItem.Pokemon(charmander)),
            items,
        )
    }

    private fun completePagingData(items: List<PokemonListItem>) = PagingData.from(
        data = items,
        sourceLoadStates = LoadStates(
            refresh = LoadState.NotLoading(endOfPaginationReached = true),
            prepend = LoadState.NotLoading(endOfPaginationReached = true),
            append = LoadState.NotLoading(endOfPaginationReached = true),
        ),
    )

    private fun pokemon(id: Int, generation: Generation?) = PokemonListItem(
        id = id,
        name = "pokemon$id",
        imageUrl = "",
        types = listOf(PokemonType.NORMAL),
        generation = generation,
    )

    private companion object {
        val GEN_I = Generation(id = 1, name = "Generation I")
        val GEN_II = Generation(id = 2, name = "Generation II")
    }
}
