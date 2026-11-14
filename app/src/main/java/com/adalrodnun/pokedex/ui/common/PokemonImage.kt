package com.adalrodnun.pokedex.ui.common

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.adalrodnun.pokedex.R
import com.adalrodnun.pokedex.ui.preview.PokedexPreviewTheme

@Composable
fun PokemonImage(
    imageUrl: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    AsyncImage(
        modifier = modifier,
        model = ImageRequest.Builder(LocalContext.current)
            .data(imageUrl)
            .crossfade(true)
            .build(),
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        placeholder = painterResource(R.drawable.ic_pokeball_placeholder),
        error = painterResource(R.drawable.ic_image_not_supported),
    )
}

@PreviewLightDark
@Composable
private fun PokemonImagePlaceholderPreview() {
    PokedexPreviewTheme {
        PokemonImage(
            modifier = Modifier.size(120.dp),
            imageUrl = "",
            contentDescription = null,
        )
    }
}
