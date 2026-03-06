package com.abilash.gotcharacters.domain.repository

import com.abilash.gotcharacters.domain.entity.Character

/**
 * Repository interface for character data.
 * Implementations live in the data layer and return [Result] for explicit error handling.
 */
interface CharacterRepository {

    suspend fun getCharacters(): Result<List<Character>>

    suspend fun getCharacterById(id: String): Result<Character?>
}
