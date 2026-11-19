package com.adalrodnun.pokedex.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.adalrodnun.pokedex.domain.model.PokemonType
import com.adalrodnun.pokedex.ui.theme.toColor

@Composable
fun PokemonTypeIcon(
    type: PokemonType,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
) {
    val painter = painterResource(type.toIconRes())

    Surface(
        modifier = modifier.size(size),
        shape = CircleShape,
        color = type.toColor()
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                modifier = Modifier
                    .padding(size * 0.2f)
                    .blur(2.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded),
                painter = painter,
                contentDescription = null,
                tint = Color.Black.copy(alpha = 0.4f),
            )
            Icon(
                modifier = Modifier.padding(size * 0.2f),
                painter = painter,
                contentDescription = stringResource(type.toLabelRes()),
                tint = Color.White,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PokemonTypeIconAllTypesPreview() {
    Column(
        modifier = Modifier.padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        PokemonType.entries.chunked(6).forEach { rowTypes ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowTypes.forEach { PokemonTypeIcon(type = it) }
            }
        }
    }
}
