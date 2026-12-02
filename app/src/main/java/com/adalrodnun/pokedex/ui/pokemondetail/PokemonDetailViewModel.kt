package com.adalrodnun.pokedex.ui.pokemondetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adalrodnun.pokedex.domain.model.DomainResult
import com.adalrodnun.pokedex.domain.usecase.GetPokemonDetailUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = PokemonDetailViewModel.Factory::class)
class PokemonDetailViewModel @AssistedInject constructor(
    @Assisted private val pokemonId: Int,
    private val getPokemonDetail: GetPokemonDetailUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<PokemonDetailUiState>(PokemonDetailUiState.Loading)
    val uiState: StateFlow<PokemonDetailUiState> = _uiState.asStateFlow()

    init {
        loadPokemon()
    }

    fun onEvent(event: PokemonDetailEvent) {
        when (event) {
            PokemonDetailEvent.Retry -> if (_uiState.value !is PokemonDetailUiState.Loading) loadPokemon()
        }
    }

    private fun loadPokemon() {
        _uiState.value = PokemonDetailUiState.Loading

        viewModelScope.launch {
            _uiState.value = when (val result = getPokemonDetail(pokemonId)) {
                is DomainResult.Success -> PokemonDetailUiState.Success(result.data)
                is DomainResult.Error -> PokemonDetailUiState.Error(result.error)
            }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(pokemonId: Int): PokemonDetailViewModel
    }
}
