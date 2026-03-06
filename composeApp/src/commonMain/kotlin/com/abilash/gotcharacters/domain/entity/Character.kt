package com.abilash.gotcharacters.domain.entity

/**
 * Domain entity representing a character.
 */
data class Character(
    val id: String,
    val name: String,
    val title: String? = null,
    val house: String? = null,
)
