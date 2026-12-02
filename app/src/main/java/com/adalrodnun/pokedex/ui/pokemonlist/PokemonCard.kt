package com.adalrodnun.pokedex.ui.pokemonlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adalrodnun.pokedex.domain.model.PokemonListItem
import com.adalrodnun.pokedex.domain.model.PokemonType
import com.adalrodnun.pokedex.ui.common.PokedexNumberChip
import com.adalrodnun.pokedex.ui.common.PokemonImage
import com.adalrodnun.pokedex.ui.common.PokemonTypeIcon
import com.adalrodnun.pokedex.ui.preview.PokemonPreviewContainer

@Composable
fun PokemonCard(
    pokemonItem: PokemonListItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
        elevation = CardDefaults.cardElevation(8.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(8.dp)
        ) {
            PokemonImage(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .align(Alignment.CenterHorizontally),
                imageUrl = pokemonItem.imageUrl,
                contentDescription = null,
            )

            PokedexNumberChip(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .align(Alignment.CenterHorizontally),
                number = pokemonItem.pokedexNumber,
            )

            Text(
                modifier = Modifier
                    .padding(vertical = 4.dp)
                    .fillMaxWidth(),
                text = pokemonItem.name,
                fontSize = 14.sp,
                lineHeight = 14.sp,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                pokemonItem.types.forEach { PokemonTypeIcon(type = it) }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun PokemonCardPreview() {
    PokemonPreviewContainer {
        PokemonCard(
            modifier = Modifier.width(110.dp),
            pokemonItem = PokemonListItem(
                id = 740,
                pokedexNumber = 740,
                name = "Crabominable",
                imageUrl = "",
                types = listOf(PokemonType.FIGHTING, PokemonType.ICE),
                generation = 7
            ),
            onClick = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun PokemonCardSingleTypePreview() {
    PokemonPreviewContainer {
        PokemonCard(
            modifier = Modifier.width(110.dp),
            pokemonItem = PokemonListItem(
                id = 133,
                pokedexNumber = 133,
                name = "Eevee",
                imageUrl = "",
                types = listOf(PokemonType.NORMAL),
                generation = 1
            ),
            onClick = {}
        )
    }
}
