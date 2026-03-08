package com.abilash.gotcharacters.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abilash.gotcharacters.domain.usecase.GetCharacterByIdUseCase
import com.abilash.gotcharacters.presentation.screen.characterdetail.CharacterDetailState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel for the character detail screen.
 * Loads character by id on init, exposes state as StateFlow.
 */
class CharacterDetailViewModel(
    private val characterId: Int,
    private val getCharacterByIdUseCase: GetCharacterByIdUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(CharacterDetailState(isLoading = true))
    val state: StateFlow<CharacterDetailState> = _state.asStateFlow()

    init {
        load()
    }

    fun retry() {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            getCharacterByIdUseCase(characterId)
                .onSuccess { character ->
                    _state.update {
                        it.copy(
                            character = character,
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
}
