package com.abilash.gotcharacters.presentation.screen.characterdetail

import com.abilash.gotcharacters.domain.entity.Character

/**
 * UI state for the character detail screen.
 */
data class CharacterDetailState(
    val character: Character? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
)
