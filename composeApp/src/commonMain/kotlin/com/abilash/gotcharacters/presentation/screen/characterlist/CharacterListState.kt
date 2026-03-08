package com.abilash.gotcharacters.presentation.screen.characterlist

import com.abilash.gotcharacters.domain.entity.Character

/**
 * UI state for the character list screen.
 * [characters] holds all loaded pages; [filteredCharacters] is the list to display (filtered when search is applied).
 */
data class CharacterListState(
    val characters: List<Character> = emptyList(),
    val filteredCharacters: List<Character> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasNextPage: Boolean = true,
    val error: String? = null,
    val searchQuery: String = "",
)
