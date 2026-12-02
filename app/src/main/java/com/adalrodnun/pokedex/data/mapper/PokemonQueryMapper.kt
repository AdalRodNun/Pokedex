package com.adalrodnun.pokedex.data.mapper

import com.adalrodnun.pokedex.data.remote.graphql.type.Boolean_comparison_exp
import com.adalrodnun.pokedex.data.remote.graphql.type.Language_bool_exp
import com.adalrodnun.pokedex.data.remote.graphql.type.Pokemon_bool_exp
import com.adalrodnun.pokedex.data.remote.graphql.type.Pokemonspecies_bool_exp
import com.adalrodnun.pokedex.data.remote.graphql.type.Pokemonspeciesname_bool_exp
import com.adalrodnun.pokedex.data.remote.graphql.type.String_comparison_exp
import com.adalrodnun.pokedex.domain.model.PokemonQuery
import com.apollographql.apollo.api.Optional

private const val ENGLISH = "en"

internal fun PokemonQuery.toSearchCriteria(): Pokemon_bool_exp =
    when (this) {
        is PokemonQuery.Browse -> Pokemon_bool_exp(is_default = isDefault())
        is PokemonQuery.Search -> Pokemon_bool_exp(
            is_default = isDefault(),
            pokemonspecy = Optional.present(
                Pokemonspecies_bool_exp(
                    pokemonspeciesnames = Optional.present(englishNameContains(name)),
                ),
            ),
        )
    }

private fun isDefault() = Optional.present(Boolean_comparison_exp(_eq = Optional.present(true)))

private fun englishNameContains(text: String) = Pokemonspeciesname_bool_exp(
    language = Optional.present(
        Language_bool_exp(
            name = Optional.present(String_comparison_exp(_eq = Optional.present(ENGLISH))),
        ),
    ),
    name = Optional.present(
        String_comparison_exp(_ilike = Optional.present("%${text.escapeForLikePattern()}%")),
    ),
)

internal fun String.escapeForLikePattern(): String = this
    .replace("\\", "\\\\")
    .replace("%", "\\%")
    .replace("_", "\\_")
