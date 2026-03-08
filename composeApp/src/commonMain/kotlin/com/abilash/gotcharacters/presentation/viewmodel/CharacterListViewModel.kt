package com.abilash.gotcharacters.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abilash.gotcharacters.domain.entity.Character
import com.abilash.gotcharacters.domain.usecase.GetCharactersUseCase
import com.abilash.gotcharacters.presentation.screen.characterlist.CharacterListState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val PAGE_SIZE = 50

class CharacterListViewModel(
    private val getCharactersUseCase: GetCharactersUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(CharacterListState())
    val state = _state.asStateFlow()

    init {
        loadCharacters()
    }

    fun loadCharacters() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null, hasNextPage = true) }
            getCharactersUseCase(0, PAGE_SIZE)
                .onSuccess { page ->
                    _state.update {
                        it.copy(
                            characters = page.items,
                            filteredCharacters = filterList(page.items, it.searchQuery),
                            isLoading = false,
                            hasNextPage = page.hasNext,
                            error = null,
                        )
                    }
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            hasNextPage = true,
                            error = e.message ?: "Failed to load characters",
                        )
                    }
                }
        }
    }

    fun loadMoreCharacters() {
        val state = _state.value
        if (state.isLoadingMore || !state.hasNextPage || state.isLoading) return

        viewModelScope.launch {
            val nextPage = state.characters.size / PAGE_SIZE
            _state.update { it.copy(isLoadingMore = true, error = null) }
            getCharactersUseCase(nextPage, PAGE_SIZE)
                .onSuccess { page ->
                    _state.update {
                        val newCharacters = it.characters + page.items
                        it.copy(
                            characters = newCharacters,
                            filteredCharacters = filterList(newCharacters, it.searchQuery),
                            isLoadingMore = false,
                            hasNextPage = page.hasNext,
                        )
                    }
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(
                            isLoadingMore = false,
                            error = e.message ?: "Failed to load more",
                        )
                    }
                }
        }
    }

    fun onSearchQueryChange(query: String) {
        _state.update {
            it.copy(
                searchQuery = query,
                filteredCharacters = filterList(it.characters, query),
            )
        }
    }

    private fun filterList(characters: List<Character>, query: String): List<Character> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return characters
        return characters.filter {
            it.name.lowercase().contains(q) ||
                    (it.culture?.lowercase()?.contains(q) == true)
        }
    }
}
