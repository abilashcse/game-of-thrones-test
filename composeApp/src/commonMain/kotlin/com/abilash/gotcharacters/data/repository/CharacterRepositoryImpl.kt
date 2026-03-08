package com.abilash.gotcharacters.data.repository

import com.abilash.gotcharacters.data.api.CharacterApiSource
import com.abilash.gotcharacters.data.mapper.toDomain
import com.abilash.gotcharacters.domain.entity.Character
import com.abilash.gotcharacters.domain.repository.CharacterRepository

/**
 * Implementation of [CharacterRepository] using [CharacterApiSource] and DTO mapping.
 * Wraps API responses in [Result] for explicit error handling.
 */
class CharacterRepositoryImpl(
    private val apiSource: CharacterApiSource,
) : CharacterRepository {

    override suspend fun getCharacters(): Result<List<Character>> = runCatching {
        apiSource.getCharacters().mapIndexed { index, dto -> dto.toDomain(index) }
    }

    override suspend fun getCharacterById(id: Int): Result<Character?> = runCatching {
        val list = apiSource.getCharacters().mapIndexed { index, dto -> dto.toDomain(index) }
        list.getOrNull(id)
    }
}
