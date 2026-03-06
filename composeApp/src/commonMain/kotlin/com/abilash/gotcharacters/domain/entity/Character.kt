package com.abilash.gotcharacters.domain.entity

/**
 * Domain entity representing a character.
 * Pure Kotlin; no framework dependencies.
 */
data class Character(
    val id: String,
    val name: String,
    val gender: String = "",
    val culture: String = "",
    val born: String = "",
    val died: String = "",
    val titles: List<String> = emptyList(),
    val aliases: List<String> = emptyList(),
    val tvSeries: List<String> = emptyList(),
    val playedBy: List<String> = emptyList(),
)
