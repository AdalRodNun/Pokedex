package com.adalrodnun.pokedex.ui.pokemondetail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.adalrodnun.pokedex.R
import com.adalrodnun.pokedex.domain.model.DomainError
import com.adalrodnun.pokedex.domain.model.PokemonDetail
import com.adalrodnun.pokedex.domain.model.PokemonType
import com.adalrodnun.pokedex.ui.common.ErrorState
import com.adalrodnun.pokedex.ui.preview.PokedexPreviewTheme
import com.adalrodnun.pokedex.ui.preview.PokemonPreviewContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonDetailContent(
    uiState: PokemonDetailUiState,
    onEvent: (PokemonDetailEvent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
            )
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center,
        ) {
            when {
                uiState.isLoading -> CircularProgressIndicator()
                uiState.error != null -> ErrorState(
                    error = uiState.error,
                    onRetry = { onEvent(PokemonDetailEvent.Retry) },
                )
                uiState.pokemon != null -> PokemonDetailInfo(pokemon = uiState.pokemon)
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun PokemonDetailContentSuccessPreview() {
    PokemonPreviewContainer {
        PokemonDetailContent(
            uiState = PokemonDetailUiState(
                isLoading = false,
                pokemon = PokemonDetail(
                    id = 133,
                    name = "Eevee",
                    imageUrl = "",
                    types = listOf(PokemonType.NORMAL),
                    heightInMeters = 0.3,
                    weightInKilograms = 6.5,
                    abilities = emptyList(),
                    stats = emptyList(),
                ),
            ),
            onEvent = {},
            onBack = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun PokemonDetailContentLoadingPreview() {
    PokedexPreviewTheme {
        PokemonDetailContent(
            uiState = PokemonDetailUiState(isLoading = true),
            onEvent = {},
            onBack = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun PokemonDetailContentErrorPreview() {
    PokedexPreviewTheme {
        PokemonDetailContent(
            uiState = PokemonDetailUiState(isLoading = false, error = DomainError.Network),
            onEvent = {},
            onBack = {},
        )
    }
}
