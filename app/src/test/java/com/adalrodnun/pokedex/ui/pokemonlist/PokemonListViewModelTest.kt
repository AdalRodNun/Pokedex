package com.adalrodnun.pokedex.ui.pokemonlist

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshots.Snapshot
import androidx.lifecycle.SavedStateHandle
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.testing.asPagingSourceFactory
import androidx.paging.testing.asSnapshot
import com.adalrodnun.pokedex.domain.model.PokemonListItem
import com.adalrodnun.pokedex.domain.model.PokemonQuery
import com.adalrodnun.pokedex.domain.model.PokemonType
import com.adalrodnun.pokedex.domain.usecase.GetPokemonListUseCase
import com.adalrodnun.pokedex.testutil.MainDispatcherRule
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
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
        every { getPokemonList(PokemonQuery.Browse) } returns flowOf(completePagingData(listOf(bulbasaur, charmander)))
        val viewModel = viewModel()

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
        every { getPokemonList(PokemonQuery.Browse) } returns flowOf(completePagingData(listOf(mew, chikorita)))
        val viewModel = viewModel()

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
        every { getPokemonList(PokemonQuery.Browse) } returns pager.flow
        val viewModel = viewModel()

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
        every { getPokemonList(PokemonQuery.Browse) } returns flowOf(completePagingData(listOf(bulbasaur, charmander)))
        val viewModel = viewModel()

        // When
        val items = viewModel.pokemonList.asSnapshot()

        // Then
        assertEquals(
            listOf(PokemonListUiItem.Pokemon(bulbasaur), PokemonListUiItem.Pokemon(charmander)),
            items,
        )
    }

    @Test
    fun `GIVEN a search, WHEN the list is collected, THEN shows the results without generation headers`() = runTest {
        // Given
        val pikachu = pokemon(id = 25, generation = GEN_I)
        val pichu = pokemon(id = 172, generation = GEN_II)
        every { getPokemonList(PokemonQuery.Search("pi")) } returns flowOf(completePagingData(listOf(pikachu, pichu)))
        val viewModel = viewModel()
        viewModel.type("pi")

        // When
        val items = viewModel.pokemonList.asSnapshot()

        // Then
        assertEquals(listOf(PokemonListUiItem.Pokemon(pikachu), PokemonListUiItem.Pokemon(pichu)), items)
    }

    @Test
    fun `GIVEN the user types quickly, WHEN the debounce elapses, THEN only searches the last text`() = runTest {
        // Given
        every { getPokemonList(any()) } returns flowOf(PagingData.empty())
        val viewModel = collectingViewModel()
        viewModel.type("p")
        advanceTimeBy(SHORTER_THAN_DEBOUNCE_MILLIS)

        // When
        viewModel.type("pi")
        advanceUntilIdle()

        // Then
        verify(exactly = 0) { getPokemonList(PokemonQuery.Search("p")) }
        verify(exactly = 1) { getPokemonList(PokemonQuery.Search("pi")) }
    }

    @Test
    fun `GIVEN a pending search, WHEN text that gives the same query is typed, THEN the debounce is not restarted`() = runTest {
        // Given
        every { getPokemonList(any()) } returns flowOf(PagingData.empty())
        val viewModel = collectingViewModel()
        viewModel.type("pika")
        advanceTimeBy(SHORTER_THAN_DEBOUNCE_MILLIS)

        // When: a trailing space, trimmed into the same query
        viewModel.type("pika ")
        advanceTimeBy(REST_OF_DEBOUNCE_MILLIS)

        // Then: searched when the first debounce ended, not one debounce after the space
        verify(exactly = 1) { getPokemonList(PokemonQuery.Search("pika")) }
    }

    @Test
    fun `GIVEN a search, WHEN the text is cleared, THEN browses again without waiting for the debounce`() = runTest {
        // Given
        every { getPokemonList(any()) } returns flowOf(PagingData.empty())
        val viewModel = collectingViewModel()
        viewModel.type("pika")
        advanceUntilIdle()

        // When
        viewModel.type("")
        runCurrent()

        // Then: once at start and once after clearing
        verify(exactly = 2) { getPokemonList(PokemonQuery.Browse) }
    }

    /** A ViewModel whose list is being collected, as the screen does, so queries reach the use case. */
    private fun TestScope.collectingViewModel(): PokemonListViewModel {
        val viewModel = viewModel()
        backgroundScope.launch { viewModel.pokemonList.collect {} }
        runCurrent()
        return viewModel
    }

    private fun viewModel() = PokemonListViewModel(getPokemonList, SavedStateHandle())

    /** Replaces the search text as the user would. Without the Compose frame loop, snapshot changes reach snapshotFlow only once applied. */
    private fun PokemonListViewModel.type(text: String) {
        searchState.setTextAndPlaceCursorAtEnd(text)
        Snapshot.sendApplyNotifications()
    }

    private fun completePagingData(items: List<PokemonListItem>) = PagingData.from(
        data = items,
        sourceLoadStates = LoadStates(
            refresh = LoadState.NotLoading(endOfPaginationReached = true),
            prepend = LoadState.NotLoading(endOfPaginationReached = true),
            append = LoadState.NotLoading(endOfPaginationReached = true),
        ),
    )

    private fun pokemon(id: Int, generation: Int?) = PokemonListItem(
        id = id,
        pokedexNumber = id,
        name = "pokemon$id",
        imageUrl = "",
        types = listOf(PokemonType.NORMAL),
        generation = generation,
    )

    private companion object {
        const val GEN_I = 1
        const val GEN_II = 2
        const val SHORTER_THAN_DEBOUNCE_MILLIS = 100L

        /** With [SHORTER_THAN_DEBOUNCE_MILLIS], one past the 300 ms debounce. */
        const val REST_OF_DEBOUNCE_MILLIS = 201L
    }
}
