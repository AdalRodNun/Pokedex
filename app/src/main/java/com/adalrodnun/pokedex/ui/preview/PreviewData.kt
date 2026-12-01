package com.adalrodnun.pokedex.ui.preview

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.adalrodnun.pokedex.domain.model.Generation
import com.adalrodnun.pokedex.domain.model.PokemonAbility
import com.adalrodnun.pokedex.domain.model.PokemonDetail
import com.adalrodnun.pokedex.domain.model.PokemonListItem
import com.adalrodnun.pokedex.domain.model.PokemonStat
import com.adalrodnun.pokedex.domain.model.PokemonType
import com.adalrodnun.pokedex.domain.model.StatType
import com.adalrodnun.pokedex.ui.pokemonlist.PokemonListUiItem
import kotlinx.coroutines.flow.flowOf

private val previewGenerationI = Generation(1, "Generation I")
private val previewGenerationII = Generation(2, "Generation II")

val previewPokemonList: List<PokemonListUiItem> = buildList {
    add(PokemonListUiItem.Header(previewGenerationI))
    repeat(5) { index ->
        add(PokemonListUiItem.Pokemon(PokemonListItem(index + 1, "Eevee", "", listOf(PokemonType.NORMAL), previewGenerationI)))
    }
    add(PokemonListUiItem.Header(previewGenerationII))
    repeat(3) { index ->
        add(PokemonListUiItem.Pokemon(PokemonListItem(index + 152, "Eevee", "", listOf(PokemonType.NORMAL), previewGenerationII)))
    }
}

val previewPokemonDetail = PokemonDetail(
    id = 133,
    name = "Eevee",
    imageUrl = "",
    types = listOf(PokemonType.NORMAL),
    heightInMeters = 0.3,
    weightInKilograms = 6.5,
    abilities = listOf(
        PokemonAbility(name = "Run Away", isHidden = false),
        PokemonAbility(name = "Adaptability", isHidden = false),
        PokemonAbility(name = "Anticipation", isHidden = true),
    ),
    stats = listOf(
        PokemonStat(type = StatType.HP, baseValue = 55),
        PokemonStat(type = StatType.ATTACK, baseValue = 55),
        PokemonStat(type = StatType.DEFENSE, baseValue = 50),
        PokemonStat(type = StatType.SPECIAL_ATTACK, baseValue = 45),
        PokemonStat(type = StatType.SPECIAL_DEFENSE, baseValue = 65),
        PokemonStat(type = StatType.SPEED, baseValue = 55),
    ),
)

@Composable
fun <T : Any> rememberPreviewPagingItems(
    items: List<T> = emptyList(),
    refresh: LoadState = LoadState.NotLoading(endOfPaginationReached = false),
    append: LoadState = LoadState.NotLoading(endOfPaginationReached = false),
): LazyPagingItems<T> {
    val pagingData = remember(items, refresh, append) {
        flowOf(
            PagingData.from(
                data = items,
                sourceLoadStates = LoadStates(
                    refresh = refresh,
                    prepend = LoadState.NotLoading(endOfPaginationReached = true),
                    append = append,
                ),
            )
        )
    }
    return pagingData.collectAsLazyPagingItems()
}
