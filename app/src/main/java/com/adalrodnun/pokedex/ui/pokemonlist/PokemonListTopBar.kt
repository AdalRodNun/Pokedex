package com.adalrodnun.pokedex.ui.pokemonlist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.adalrodnun.pokedex.R
import com.adalrodnun.pokedex.ui.preview.PokedexPreviewTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonListTopBar(
    searchState: TextFieldState,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.background(MaterialTheme.colorScheme.surface)) {
        TopAppBar(
            title = {
                Text(
                    text = stringResource(R.string.pokemon_list_title),
                    fontWeight = FontWeight.Bold,
                )
            },
        )
        PokemonSearchField(
            modifier = Modifier
                .windowInsetsPadding(TopAppBarDefaults.windowInsets.only(WindowInsetsSides.Horizontal))
                .padding(horizontal = 16.dp, vertical = 8.dp),
            state = searchState,
        )
    }
}

@PreviewLightDark
@Composable
private fun PokemonListTopBarPreview() {
    PokedexPreviewTheme {
        PokemonListTopBar(
            searchState = rememberTextFieldState(),
        )
    }
}
