package com.adalrodnun.pokedex.ui.preview

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import coil3.annotation.ExperimentalCoilApi
import coil3.asImage
import coil3.compose.AsyncImagePreviewHandler
import coil3.compose.LocalAsyncImagePreviewHandler
import com.adalrodnun.pokedex.R

@OptIn(ExperimentalCoilApi::class)
@Composable
fun PokemonPreviewContainer(content: @Composable () -> Unit) {
    val context = LocalContext.current

    val previewHandler = remember {
        AsyncImagePreviewHandler {
            val drawable = ContextCompat.getDrawable(context, R.drawable.eevee_dummy)
                ?: throw IllegalArgumentException("Resource not found")
            drawable.asImage()
        }
    }

    CompositionLocalProvider(LocalAsyncImagePreviewHandler provides previewHandler) {
        PokedexPreviewTheme(content = content)
    }
}
