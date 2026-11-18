package com.adalrodnun.pokedex.ui.pokemonlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.adalrodnun.pokedex.domain.model.PokemonListItem
import com.adalrodnun.pokedex.domain.repository.PokemonRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PokemonListViewModel @Inject constructor(
    repository: PokemonRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PokemonListUiState())
    val uiState: StateFlow<PokemonListUiState> = _uiState.asStateFlow()

    val pokemonList: Flow<PagingData<PokemonListItem>> =
        repository.getPokemonList().cachedIn(viewModelScope)

    private val _navigationEvent = Channel<String>()
    val navigationEvent: Flow<String> = _navigationEvent.receiveAsFlow()

    fun onEvent(event: PokemonListEvent) {
        when (event) {
            is PokemonListEvent.PokemonClicked -> viewModelScope.launch {
                _navigationEvent.send(event.pokemonName)
            }
        }
    }
}
