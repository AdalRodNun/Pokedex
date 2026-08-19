package com.adalrodnun.pokedex.ui.pokemonlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adalrodnun.pokedex.domain.repository.PokemonRepository
import com.adalrodnun.pokedex.util.Constants.PAGE_SIZE
import com.adalrodnun.pokedex.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PokemonListViewModel @Inject constructor(
    private val repository: PokemonRepository
) : ViewModel() {

    private var currentPage = 0

    private val _uiState = MutableStateFlow(PokemonListUiState())
    val uiState: StateFlow<PokemonListUiState> = _uiState.asStateFlow()

    private val _navigationEvent = Channel<String>()
    val navigationEvent: Flow<String> = _navigationEvent.receiveAsFlow()

    init {
        loadPokemonPaginated()
    }

    fun onEvent(event: PokemonListEvent) {
        when (event) {
            is PokemonListEvent.LoadMore -> loadPokemonPaginated()
            is PokemonListEvent.PokemonClicked -> viewModelScope.launch {
                _navigationEvent.send(event.pokemonName)
            }
        }
    }

    private fun loadPokemonPaginated() {
        if (_uiState.value.isLoading || _uiState.value.endReached) return
        _uiState.update {it.copy(isLoading = true)}

        viewModelScope.launch {
            when(val result = repository.getPokemonList(PAGE_SIZE, currentPage * PAGE_SIZE)) {
                is Resource.Success -> {
                    currentPage++
                    val newList = _uiState.value.pokemonList + result.data.pokemonList
                    val endReached = currentPage * PAGE_SIZE >= result.data.totalCount

                    _uiState.update {
                        it.copy(
                            pokemonList = newList,
                            isLoading = false,
                            error = null,
                            endReached = endReached
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {it.copy(isLoading = false, error = result.message)}
                }
                is Resource.Loading -> {}
            }
        }
    }
}
