package com.abilash.gotcharacters.data.mapper

import com.abilash.gotcharacters.data.dto.CharacterDto
import com.abilash.gotcharacters.domain.entity.Character

/**
 * Maps [CharacterDto] to domain [Character].
 * Uses [index] as stable id when API does not provide one.
 */
fun CharacterDto.toDomain(index: Int): Character = Character(
    id = index.toString(),
    name = name,
    gender = gender,
    culture = culture,
    born = born,
    died = died,
    titles = titles,
    aliases = aliases.filter { it.isNotBlank() },
    tvSeries = tvSeries.map { seasonToRomanOrIdentity(it) },
    playedBy = playedBy,
)

/**
 * Converts "Season N" (case-insensitive) to Roman numeral (e.g. "Season 1" or "season 1" -> "Season I").
 * Returns the original string if pattern does not match.
 */
fun seasonToRomanOrIdentity(seasonLabel: String): String {
    val prefix = "Season "
    if (!seasonLabel.startsWith(prefix, ignoreCase = true)) return seasonLabel
    val suffix = seasonLabel.drop(prefix.length)
    val num = suffix.trimStart().toIntOrNull() ?: return seasonLabel
    return prefix + toRoman(num)
}

private val ROMAN_VALUES = listOf(
    1000 to "M", 900 to "CM", 500 to "D", 400 to "CD",
    100 to "C", 90 to "XC", 50 to "L", 40 to "XL",
    10 to "X", 9 to "IX", 5 to "V", 4 to "IV", 1 to "I"
)

private fun toRoman(n: Int): String {
    if (n <= 0) return n.toString()
    var value = n
    return buildString {
        for ((v, s) in ROMAN_VALUES) {
            while (value >= v) {
                append(s)
                value -= v
            }
        }
    }
}
