package com.abilash.gotcharacters.domain.repository

import com.abilash.gotcharacters.domain.entity.Character
import com.abilash.gotcharacters.domain.model.PageResult

/**
 * Repository interface for character data.
 * Implementations live in the data layer and return [Result] for explicit error handling.
 */
interface CharacterRepository {

    /**
     * Fetches one page of characters. Use for scalable list loading.
     */
    suspend fun getCharactersPage(page: Int, pageSize: Int): Result<PageResult<Character>>

    suspend fun getCharacterById(id: Int): Result<Character?>
}
