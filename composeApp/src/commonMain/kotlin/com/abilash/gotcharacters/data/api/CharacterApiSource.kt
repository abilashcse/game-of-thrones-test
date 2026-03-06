package com.abilash.gotcharacters.data.api

import com.abilash.gotcharacters.data.dto.CharacterDto

/**
 * Data source interface for character API.
 * Implementation is isolated (e.g. Ktor client) for testability.
 */
interface CharacterApiSource {

    suspend fun getCharacters(): List<CharacterDto>
}
