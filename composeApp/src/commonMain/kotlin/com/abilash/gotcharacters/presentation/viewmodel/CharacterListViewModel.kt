package com.abilash.gotcharacters.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abilash.gotcharacters.domain.entity.Character
import com.abilash.gotcharacters.domain.usecase.GetCharactersUseCase
import com.abilash.gotcharacters.presentation.screen.characterlist.CharacterListState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel for the character list screen.
 * Loads characters on init, exposes state as StateFlow, filters in memory by search query.
 */
class CharacterListViewModel(
    private val getCharactersUseCase: GetCharactersUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(CharacterListState(isLoading = true))
    val state: StateFlow<CharacterListState> = _state.asStateFlow()

    private var fullCharacterList: List<Character> = emptyList()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            getCharactersUseCase()
                .onSuccess { list ->
                    fullCharacterList = list
                    val query = _state.value.searchQuery
                    _state.update {
                        it.copy(
                            characters = filteredList(fullCharacterList, query),
                            isLoading = false,
                            error = null,
                        )
                    }
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = e.message ?: "Unknown error",
                        )
                    }
                }
        }
    }

    fun setSearchQuery(query: String) {
        _state.update { current ->
            current.copy(
                searchQuery = query,
                characters = filteredList(fullCharacterList, query),
            )
        }
    }

    private fun filteredList(list: List<Character>, query: String): List<Character> {
        if (query.isBlank()) return list
        val lower = query.lowercase()
        return list.filter { char ->
            char.name.lowercase().contains(lower) || char.culture.lowercase().contains(lower)
        }
    }
}
