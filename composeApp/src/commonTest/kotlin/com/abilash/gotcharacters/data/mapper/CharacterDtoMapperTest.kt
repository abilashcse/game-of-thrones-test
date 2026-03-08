package com.abilash.gotcharacters.data.mapper

import com.abilash.gotcharacters.data.dto.CharacterDto
import kotlin.test.Test
import kotlin.test.assertEquals

class CharacterDtoMapperTest {

    @Test
    fun toDomain_usesIndexAsId() {
        val dto = CharacterDto(name = "Eddard Stark")
        val character = dto.toDomain(42)
        assertEquals(42, character.id)
        assertEquals("Eddard Stark", character.name)
    }

    @Test
    fun toDomain_mapsAllFields() {
        val dto = CharacterDto(
            name = "Jon Snow",
            gender = "Male",
            culture = "Northmen",
            born = "In 283 AC",
            died = "",
            titles = listOf("Lord Commander"),
            aliases = listOf("Lord Snow", ""),
            tvSeries = listOf("Season 1", "Season 2"),
            playedBy = listOf("Kit Harington"),
        )
        val character = dto.toDomain(0)
        assertEquals(0, character.id)
        assertEquals("Jon Snow", character.name)
        assertEquals("Male", character.gender)
        assertEquals("Northmen", character.culture)
        assertEquals("In 283 AC", character.born)
        assertEquals(listOf("Lord Commander"), character.titles)
        assertEquals(listOf("Lord Snow"), character.aliases) // blank filtered out
        assertEquals(listOf("Season I", "Season II"), character.tvSeries)
        assertEquals(listOf("Kit Harington"), character.playedBy)
    }

    @Test
    fun seasonToRomanOrIdentity_convertsSeasonNumber() {
        assertEquals("Season I", seasonToRomanOrIdentity("Season 1"))
        assertEquals("Season II", seasonToRomanOrIdentity("Season 2"))
        assertEquals("Season VI", seasonToRomanOrIdentity("Season 6"))
    }

    @Test
    fun seasonToRomanOrIdentity_returnsIdentityWhenNotSeason() {
        assertEquals("Other", seasonToRomanOrIdentity("Other"))
        assertEquals("Season X", seasonToRomanOrIdentity("Season X"))
    }

    @Test
    fun seasonToRomanOrIdentity_handlesLowerCaseAndMixedCase() {
        assertEquals("Season I", seasonToRomanOrIdentity("season 1"))
        assertEquals("Season II", seasonToRomanOrIdentity("SEASON 2"))
        assertEquals("Season VI", seasonToRomanOrIdentity("Season 6"))
    }

    @Test
    fun seasonToRomanOrIdentity_convertsFourNineTen() {
        assertEquals("Season IV", seasonToRomanOrIdentity("Season 4"))
        assertEquals("Season IX", seasonToRomanOrIdentity("Season 9"))
        assertEquals("Season X", seasonToRomanOrIdentity("Season 10"))
    }

    @Test
    fun toDomain_mapsDiedField() {
        val dto = CharacterDto(name = "Ned", culture = "", died = "In 298 AC")
        val character = dto.toDomain(0)
        assertEquals("In 298 AC", character.died)
    }
}
