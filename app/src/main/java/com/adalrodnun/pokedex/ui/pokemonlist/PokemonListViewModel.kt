package com.adalrodnun.pokedex.ui.pokemonlist

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.SavedStateHandleSaveableApi
import androidx.lifecycle.viewmodel.compose.saveable
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.adalrodnun.pokedex.domain.model.PokemonQuery
import com.adalrodnun.pokedex.domain.usecase.GetPokemonListUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@HiltViewModel
class PokemonListViewModel @Inject constructor(
    private val getPokemonList: GetPokemonListUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PokemonListUiState())
    val uiState: StateFlow<PokemonListUiState> = _uiState.asStateFlow()

    @OptIn(SavedStateHandleSaveableApi::class)
    val searchState: TextFieldState by savedStateHandle.saveable(saver = TextFieldState.Saver) { TextFieldState() }

    @OptIn(ExperimentalCoroutinesApi::class)
    val pokemonList: Flow<PagingData<PokemonListUiItem>> = observePokemonQuery()
        .flatMapLatest { query ->
            getPokemonList(query).map { pagingData -> pagingData.toUiItems(query) }
        }
        .cachedIn(viewModelScope)

    fun onEvent(event: PokemonListEvent) {}

    @OptIn(FlowPreview::class)
    private fun observePokemonQuery(): Flow<PokemonQuery> = snapshotFlow { searchState.text.toString() }
        .map { text -> PokemonQuery.browseOrSearch(text) }
        .distinctUntilChanged()
        .debounce { query -> if (query is PokemonQuery.Search) SEARCH_DEBOUNCE_MILLIS else 0L }
        .distinctUntilChanged()

    private companion object {
        const val SEARCH_DEBOUNCE_MILLIS = 300L
    }
}
