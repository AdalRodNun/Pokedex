package com.adalrodnun.pokedex.ui.pokemondetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.adalrodnun.pokedex.domain.model.DomainResult
import com.adalrodnun.pokedex.domain.repository.PokemonRepository
import com.adalrodnun.pokedex.ui.navigation.RoutingNames.PokemonDetailRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PokemonDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: PokemonRepository,
) : ViewModel() {

    private val pokemonName = savedStateHandle.toRoute<PokemonDetailRoute>().pokemonName

    private val _uiState = MutableStateFlow(PokemonDetailUiState())
    val uiState: StateFlow<PokemonDetailUiState> = _uiState.asStateFlow()

    init {
        loadPokemon()
    }

    fun onEvent(event: PokemonDetailEvent) {
        when (event) {
            PokemonDetailEvent.Retry -> if (!_uiState.value.isLoading) loadPokemon()
        }
    }

    private fun loadPokemon() {
        _uiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            when (val result = repository.getPokemonInfo(pokemonName)) {
                is DomainResult.Success -> _uiState.update {
                    it.copy(pokemon = result.data, isLoading = false)
                }
                is DomainResult.Error -> _uiState.update {
                    it.copy(isLoading = false, error = result.error)
                }
            }
        }
    }
}
