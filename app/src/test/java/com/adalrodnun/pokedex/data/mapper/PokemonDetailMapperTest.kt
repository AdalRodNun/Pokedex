package com.adalrodnun.pokedex.data.mapper

import com.adalrodnun.pokedex.data.remote.dto.NamedApiResourceDto
import com.adalrodnun.pokedex.data.remote.dto.PokemonAbilityDto
import com.adalrodnun.pokedex.data.remote.dto.PokemonDto
import com.adalrodnun.pokedex.data.remote.dto.PokemonOfficialArtworkDto
import com.adalrodnun.pokedex.data.remote.dto.PokemonSpritesDto
import com.adalrodnun.pokedex.data.remote.dto.PokemonSpritesOtherDto
import com.adalrodnun.pokedex.data.remote.dto.PokemonStatDto
import com.adalrodnun.pokedex.data.remote.dto.PokemonTypeDto
import com.adalrodnun.pokedex.domain.model.PokemonAbility
import com.adalrodnun.pokedex.domain.model.PokemonStat
import com.adalrodnun.pokedex.domain.model.PokemonType
import com.adalrodnun.pokedex.domain.model.StatType
import com.adalrodnun.pokedex.util.Constants.POKEMON_IMAGE_BASE_URL
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PokemonDetailMapperTest {

    @Test
    fun `maps basic fields and converts units to meters and kilograms`() {
        val detail = pokemonDto(height = 7, weight = 69).toDomain()

        assertEquals(1, detail.id)
        assertEquals("bulbasaur", detail.name)
        assertEquals(0.7, detail.heightInMeters, DELTA)
        assertEquals(6.9, detail.weightInKilograms, DELTA)
    }

    @Test
    fun `orders types by slot and ignores unknown types`() {
        val detail = pokemonDto(
            types = listOf(
                PokemonTypeDto(slot = 2, type = resource("poison")),
                PokemonTypeDto(slot = 3, type = resource("stellar")),
                PokemonTypeDto(slot = 1, type = resource("grass")),
            )
        ).toDomain()

        assertEquals(listOf(PokemonType.GRASS, PokemonType.POISON), detail.types)
    }

    @Test
    fun `orders abilities by slot and keeps hidden flag`() {
        val detail = pokemonDto(
            abilities = listOf(
                PokemonAbilityDto(isHidden = true, slot = 3, ability = resource("chlorophyll")),
                PokemonAbilityDto(isHidden = false, slot = 1, ability = resource("overgrow")),
            )
        ).toDomain()

        assertEquals(
            listOf(
                PokemonAbility(name = "overgrow", isHidden = false),
                PokemonAbility(name = "chlorophyll", isHidden = true),
            ),
            detail.abilities,
        )
    }

    @Test
    fun `maps hyphenated stat names and ignores unknown stats`() {
        val detail = pokemonDto(
            stats = listOf(
                PokemonStatDto(stat = resource("hp"), effort = 0, baseStat = 45),
                PokemonStatDto(stat = resource("special-attack"), effort = 1, baseStat = 65),
                PokemonStatDto(stat = resource("accuracy"), effort = 0, baseStat = 100),
            )
        ).toDomain()

        assertEquals(
            listOf(
                PokemonStat(type = StatType.HP, baseValue = 45),
                PokemonStat(type = StatType.SPECIAL_ATTACK, baseValue = 65),
            ),
            detail.stats,
        )
    }

    @Test
    fun `prefers official artwork for the image`() {
        val detail = pokemonDto(
            sprites = PokemonSpritesDto(
                frontDefault = "front.png",
                other = PokemonSpritesOtherDto(PokemonOfficialArtworkDto(frontDefault = "artwork.png")),
            )
        ).toDomain()

        assertEquals("artwork.png", detail.imageUrl)
    }

    @Test
    fun `falls back to front sprite when there is no official artwork`() {
        val detail = pokemonDto(
            sprites = PokemonSpritesDto(frontDefault = "front.png", other = null)
        ).toDomain()

        assertEquals("front.png", detail.imageUrl)
    }

    @Test
    fun `builds image url from id when the api returns no sprites`() {
        val detail = pokemonDto(
            sprites = PokemonSpritesDto(frontDefault = null, other = null)
        ).toDomain()

        assertEquals("${POKEMON_IMAGE_BASE_URL}1.png", detail.imageUrl)
    }

    @Test
    fun `type and stat parsing return null for unknown values`() {
        assertNull("shadow".toPokemonType())
        assertNull("evasion".toStatType())
        assertEquals(PokemonType.FIRE, "FIRE".toPokemonType())
        assertEquals(StatType.SPECIAL_DEFENSE, "special-defense".toStatType())
    }

    private fun resource(name: String) = NamedApiResourceDto(name = name, url = "")

    private fun pokemonDto(
        height: Int = 7,
        weight: Int = 69,
        types: List<PokemonTypeDto> = emptyList(),
        abilities: List<PokemonAbilityDto> = emptyList(),
        stats: List<PokemonStatDto> = emptyList(),
        sprites: PokemonSpritesDto = PokemonSpritesDto(frontDefault = null, other = null),
    ) = PokemonDto(
        id = 1,
        name = "bulbasaur",
        height = height,
        weight = weight,
        baseExperience = 64,
        types = types,
        abilities = abilities,
        stats = stats,
        sprites = sprites,
    )

    private companion object {
        const val DELTA = 0.0001
    }
}
