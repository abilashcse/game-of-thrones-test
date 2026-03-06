package com.abilash.gotcharacters.domain.usecase

import com.abilash.gotcharacters.domain.entity.Character
import com.abilash.gotcharacters.domain.repository.CharacterRepository

/**
 * Single-purpose use case: fetch all characters.
 * Delegates to the repository only; returns [Result] for explicit error handling.
 */
class GetCharactersUseCase(
    private val repository: CharacterRepository,
) {

    suspend operator fun invoke(): Result<List<Character>> = repository.getCharacters()
}
