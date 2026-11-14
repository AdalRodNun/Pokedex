package com.adalrodnun.pokedex.ui.preview

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import com.adalrodnun.pokedex.ui.theme.PokedexTheme

@Composable
fun PokedexPreviewTheme(content: @Composable () -> Unit) {
    PokedexTheme {
        Surface(content = content)
    }
}
