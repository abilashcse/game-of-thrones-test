package com.abilash.gotcharacters.domain.usecase

import com.abilash.gotcharacters.domain.entity.Character
import com.abilash.gotcharacters.domain.repository.CharacterRepository

/**
 * Single-purpose use case: fetch a character by id.
 * Delegates to the repository only; returns [Result] for explicit error handling.
 */
class GetCharacterByIdUseCase(
    private val repository: CharacterRepository,
) {

    suspend operator fun invoke(id: String): Result<Character?> = repository.getCharacterById(id)
}
