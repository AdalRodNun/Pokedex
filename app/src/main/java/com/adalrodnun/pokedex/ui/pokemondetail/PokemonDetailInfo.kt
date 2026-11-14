package com.adalrodnun.pokedex.ui.pokemondetail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.adalrodnun.pokedex.R
import com.adalrodnun.pokedex.domain.model.PokemonDetail
import com.adalrodnun.pokedex.domain.model.PokemonType
import com.adalrodnun.pokedex.ui.common.PokemonTypeBadge
import com.adalrodnun.pokedex.ui.preview.PokemonPreviewContainer
import com.adalrodnun.pokedex.ui.theme.toColor

@Composable
internal fun PokemonDetailInfo(
    pokemon: PokemonDetail,
    modifier: Modifier = Modifier,
) {
    val displayName = pokemon.name.replaceFirstChar { it.uppercase() }
    val mainTypeColor = pokemon.types.firstOrNull()?.toColor() ?: MaterialTheme.colorScheme.surfaceVariant

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SubcomposeAsyncImage(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(mainTypeColor.copy(alpha = 0.3f)),
            model = pokemon.imageUrl,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            loading = {
                Box(contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            },
        )

        Column(
            modifier = modifier.semantics(mergeDescendants = true) {},
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.pokemon_number, pokemon.id),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = displayName,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            pokemon.types.forEach { PokemonTypeBadge(type = it) }
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            PokemonMeasure(
                modifier = Modifier.weight(1f),
                value = stringResource(R.string.detail_weight_value, pokemon.weightInKilograms),
                label = stringResource(R.string.detail_weight),
            )
            PokemonMeasure(
                modifier = Modifier.weight(1f),
                value = stringResource(R.string.detail_height_value, pokemon.heightInMeters),
                label = stringResource(R.string.detail_height),
            )
        }
    }
}

@Composable
private fun PokemonMeasure(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@PreviewLightDark
@Composable
private fun PokemonDetailInfoPreview() {
    PokemonPreviewContainer {
        PokemonDetailInfo(
            pokemon = PokemonDetail(
                id = 133,
                name = "Eevee",
                imageUrl = "",
                types = listOf(PokemonType.NORMAL, PokemonType.FLYING),
                heightInMeters = 0.5,
                weightInKilograms = 30.5,
                abilities = emptyList(),
                stats = emptyList(),
            ),
        )
    }
}
