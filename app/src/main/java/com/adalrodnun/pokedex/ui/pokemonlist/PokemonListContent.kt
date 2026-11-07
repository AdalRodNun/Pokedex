package com.adalrodnun.pokedex.ui.pokemonlist

import  androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adalrodnun.pokedex.R
import com.adalrodnun.pokedex.domain.model.PokemonListItem
import com.adalrodnun.pokedex.domain.model.PokemonType
import com.adalrodnun.pokedex.ui.preview.PokemonPreviewContainer

@Composable
fun PokemonListContent(
    uiState: PokemonListUiState,
    onEvent: (PokemonListEvent) -> Unit
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        content = { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp)
            ) {
                Image(
                    modifier = Modifier
                        .width(250.dp)
                        .align(CenterHorizontally),
                    painter = painterResource(id = R.drawable.pokemon_logo),
                    contentDescription = "Pokemon logo"
                )

                PokemonListGrid(
                    uiState = uiState,
                    onEvent = onEvent
                )
            }
        }
    )
}

@Preview
@Composable
fun PokemonListContentPreview() {
    PokemonPreviewContainer {
        PokemonListContent(
            uiState = PokemonListUiState(
                pokemonList = List(8) {
                    PokemonListItem(133, "Eevee", "", listOf(PokemonType.NORMAL))
                }
            ),
            onEvent = {}
        )
    }
}
