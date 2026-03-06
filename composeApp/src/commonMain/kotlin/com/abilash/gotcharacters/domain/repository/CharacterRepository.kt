package com.abilash.gotcharacters.domain.repository

import com.abilash.gotcharacters.domain.entity.Character

/**
 * Repository interface for character data.
 * Implementations live in the data layer.
 */
interface CharacterRepository {

    suspend fun getCharacters(): List<Character>

    suspend fun getCharacterById(id: String): Character?
}
