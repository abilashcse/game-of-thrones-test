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
            _state.update { it.copy(isLoading = true, error = null) }
            getCharactersUseCase()
                .onSuccess { list ->
                    _state.update {
                        it.copy(
                            characters = list,
                            filteredCharacters = filterList(list, it.searchQuery),
                            isLoading = false,
                            error = null,
                        )
                    }
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = e.message ?: "Failed to load characters",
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
