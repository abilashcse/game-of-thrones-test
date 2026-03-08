package com.abilash.gotcharacters.domain.entity

/**
 * Domain entity representing a character.
 * Pure Kotlin; no framework dependencies.
 */
data class Character(
    val id: Int,
    val name: String,
    val gender: String? = null,
    val culture: String?,
    val born: String? = null,
    val died: String?,
    val titles: List<String> = emptyList(),
    val aliases: List<String> = emptyList(),
    val tvSeries: List<String> = emptyList(),
    val playedBy: List<String> = emptyList(),
)
