package com.abilash.gotcharacters.domain.usecase

import com.abilash.gotcharacters.domain.entity.Character
import com.abilash.gotcharacters.domain.model.PageResult
import com.abilash.gotcharacters.domain.repository.CharacterRepository

/**
 * Single-purpose use case: fetch one page of characters.
 * Use for scalable list loading; delegates to the repository.
 */
class GetCharactersUseCase(
    private val repository: CharacterRepository,
) {

    suspend operator fun invoke(page: Int, pageSize: Int): Result<PageResult<Character>> =
        repository.getCharactersPage(page, pageSize)
}
