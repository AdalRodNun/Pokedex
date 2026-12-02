package com.adalrodnun.pokedex.data.mapper

import com.adalrodnun.pokedex.data.remote.graphql.type.Boolean_comparison_exp
import com.adalrodnun.pokedex.data.remote.graphql.type.Language_bool_exp
import com.adalrodnun.pokedex.data.remote.graphql.type.Pokemon_bool_exp
import com.adalrodnun.pokedex.data.remote.graphql.type.Pokemonspecies_bool_exp
import com.adalrodnun.pokedex.data.remote.graphql.type.Pokemonspeciesname_bool_exp
import com.adalrodnun.pokedex.data.remote.graphql.type.String_comparison_exp
import com.adalrodnun.pokedex.domain.model.PokemonQuery
import com.apollographql.apollo.api.Optional
import org.junit.Assert.assertEquals
import org.junit.Test

class PokemonQueryMapperTest {

    @Test
    fun `GIVEN browse, WHEN mapped, THEN only filters default forms`() {
        // Given
        val query = PokemonQuery.Browse

        // When
        val criteria = query.toSearchCriteria()

        // Then
        assertEquals(
            Pokemon_bool_exp(is_default = Optional.present(Boolean_comparison_exp(_eq = Optional.present(true)))),
            criteria,
        )
    }

    @Test
    fun `GIVEN a search, WHEN mapped, THEN keeps default forms only`() {
        // Given
        val query = PokemonQuery.Search("pika")

        // When
        val criteria = query.toSearchCriteria()

        // Then
        assertEquals(Boolean_comparison_exp(_eq = Optional.present(true)), criteria.is_default.getOrNull())
    }

    @Test
    fun `GIVEN a search, WHEN mapped, THEN matches the english species name containing the text`() {
        // Given
        val query = PokemonQuery.Search("mr. mime")

        // When
        val criteria = query.toSearchCriteria()

        // Then
        assertEquals(
            Pokemon_bool_exp(
                is_default = Optional.present(Boolean_comparison_exp(_eq = Optional.present(true))),
                pokemonspecy = Optional.present(
                    Pokemonspecies_bool_exp(
                        pokemonspeciesnames = Optional.present(
                            Pokemonspeciesname_bool_exp(
                                language = Optional.present(
                                    Language_bool_exp(
                                        name = Optional.present(String_comparison_exp(_eq = Optional.present("en"))),
                                    ),
                                ),
                                name = Optional.present(String_comparison_exp(_ilike = Optional.present("%mr. mime%"))),
                            ),
                        ),
                    ),
                ),
            ),
            criteria,
        )
    }

    @Test
    fun `GIVEN text with like wildcards, WHEN escaped, THEN they match literally`() {
        // Given
        val text = """50%_\"""

        // When
        val escaped = text.escapeForLikePattern()

        // Then
        assertEquals("""50\%\_\\""", escaped)
    }
}
