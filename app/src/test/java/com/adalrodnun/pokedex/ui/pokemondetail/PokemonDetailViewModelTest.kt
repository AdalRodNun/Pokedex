package com.adalrodnun.pokedex.ui.pokemondetail

import androidx.lifecycle.SavedStateHandle
import androidx.navigation.toRoute
import com.adalrodnun.pokedex.domain.model.DomainError
import com.adalrodnun.pokedex.domain.model.DomainResult
import com.adalrodnun.pokedex.domain.model.PokemonDetail
import com.adalrodnun.pokedex.domain.model.PokemonType
import com.adalrodnun.pokedex.domain.repository.PokemonRepository
import com.adalrodnun.pokedex.testutil.MainDispatcherRule
import com.adalrodnun.pokedex.ui.navigation.RoutingNames.PokemonDetailRoute
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PokemonDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<PokemonRepository>()

    @Before
    fun setUp() {
        mockkStatic("androidx.navigation.SavedStateHandleKt")
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `GIVEN a route with a pokemon name, WHEN the ViewModel is created, THEN requests that pokemon`() = runTest {
        // Given
        coEvery { repository.getPokemonInfo(any()) } returns DomainResult.Success(eevee())

        // When
        viewModel(pokemonName = "eevee")
        advanceUntilIdle()

        // Then
        coVerify(exactly = 1) { repository.getPokemonInfo("eevee") }
    }

    @Test
    fun `GIVEN a pending request, WHEN the ViewModel is created, THEN the state is loading`() = runTest {
        // Given
        coEvery { repository.getPokemonInfo(any()) } returns DomainResult.Success(eevee())

        // When: coroutines haven't run yet
        val viewModel = viewModel()

        // Then
        assertEquals(PokemonDetailUiState(isLoading = true), viewModel.uiState.value)
    }

    @Test
    fun `GIVEN the repository succeeds, WHEN loaded, THEN shows the pokemon`() = runTest {
        // Given
        coEvery { repository.getPokemonInfo(any()) } returns DomainResult.Success(eevee())

        // When
        val viewModel = viewModel()
        advanceUntilIdle()

        // Then
        assertEquals(
            PokemonDetailUiState(pokemon = eevee(), isLoading = false, error = null),
            viewModel.uiState.value,
        )
    }

    @Test
    fun `GIVEN the pokemon does not exist, WHEN loaded, THEN shows a NotFound error`() = runTest {
        // Given
        coEvery { repository.getPokemonInfo(any()) } returns DomainResult.Error(DomainError.NotFound)

        // When
        val viewModel = viewModel()
        advanceUntilIdle()

        // Then
        assertEquals(
            PokemonDetailUiState(pokemon = null, isLoading = false, error = DomainError.NotFound),
            viewModel.uiState.value,
        )
    }

    @Test
    fun `GIVEN a failed load, WHEN Retry succeeds, THEN shows the pokemon and clears the error`() = runTest {
        // Given: first call fails, the second one succeeds
        coEvery { repository.getPokemonInfo(any()) } returnsMany listOf(
            DomainResult.Error(DomainError.Network),
            DomainResult.Success(eevee()),
        )
        val viewModel = viewModel()
        advanceUntilIdle()

        // When
        viewModel.onEvent(PokemonDetailEvent.Retry)
        advanceUntilIdle()

        // Then
        assertEquals(
            PokemonDetailUiState(pokemon = eevee(), isLoading = false, error = null),
            viewModel.uiState.value,
        )
    }

    @Test
    fun `GIVEN a load in progress, WHEN Retry is sent, THEN it does not request again`() = runTest {
        // Given: the initial load hasn't finished yet
        coEvery { repository.getPokemonInfo(any()) } returns DomainResult.Success(eevee())
        val viewModel = viewModel()

        // When
        viewModel.onEvent(PokemonDetailEvent.Retry)
        advanceUntilIdle()

        // Then
        coVerify(exactly = 1) { repository.getPokemonInfo(any()) }
    }

    @Test
    fun `GIVEN an error, WHEN Retry is sent, THEN the state goes back to loading and clears the error`() = runTest {
        // Given
        coEvery { repository.getPokemonInfo(any()) } returns DomainResult.Error(DomainError.Network)
        val viewModel = viewModel()
        advanceUntilIdle()

        // When: the retry request hasn't finished yet
        viewModel.onEvent(PokemonDetailEvent.Retry)

        // Then
        assertEquals(PokemonDetailUiState(isLoading = true, error = null), viewModel.uiState.value)
    }

    @Test
    fun `GIVEN a failed retry, WHEN loaded, THEN shows the new error`() = runTest {
        // Given: first call fails with Network, the retry fails with Server
        coEvery { repository.getPokemonInfo(any()) } returnsMany listOf(
            DomainResult.Error(DomainError.Network),
            DomainResult.Error(DomainError.Server),
        )
        val viewModel = viewModel()
        advanceUntilIdle()

        // When
        viewModel.onEvent(PokemonDetailEvent.Retry)
        advanceUntilIdle()

        // Then
        assertEquals(
            PokemonDetailUiState(pokemon = null, isLoading = false, error = DomainError.Server),
            viewModel.uiState.value,
        )
    }

    private fun viewModel(pokemonName: String = "eevee"): PokemonDetailViewModel {
        val savedStateHandle = mockk<SavedStateHandle> {
            every { toRoute<PokemonDetailRoute>() } returns PokemonDetailRoute(pokemonName)
        }
        return PokemonDetailViewModel(savedStateHandle = savedStateHandle, repository = repository)
    }

    private fun eevee() = PokemonDetail(
        id = 133,
        name = "eevee",
        imageUrl = "",
        types = listOf(PokemonType.NORMAL),
        heightInMeters = 0.3,
        weightInKilograms = 6.5,
        abilities = emptyList(),
        stats = emptyList(),
    )
}
