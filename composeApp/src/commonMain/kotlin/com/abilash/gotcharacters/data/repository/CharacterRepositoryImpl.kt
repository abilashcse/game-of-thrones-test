package com.abilash.gotcharacters.data.repository

import com.abilash.gotcharacters.data.api.CharacterApiSource
import com.abilash.gotcharacters.data.mapper.toDomain
import com.abilash.gotcharacters.domain.entity.Character
import com.abilash.gotcharacters.domain.model.PageResult
import com.abilash.gotcharacters.domain.repository.CharacterRepository

private const val DEFAULT_PAGE_SIZE = 50

/**
 * Implementation of [CharacterRepository] using [CharacterApiSource] and DTO mapping.
 * Wraps API responses in [Result] for explicit error handling.
 */
class CharacterRepositoryImpl(
    private val apiSource: CharacterApiSource,
) : CharacterRepository {

    override suspend fun getCharactersPage(page: Int, pageSize: Int): Result<PageResult<Character>> = runCatching {
        val result = apiSource.getCharactersPage(page, pageSize)
        val startIndex = page * pageSize
        val items = result.items.mapIndexed { index, dto -> dto.toDomain(startIndex + index) }
        PageResult(items = items, hasNext = result.hasNext)
    }

    override suspend fun getCharacterById(id: Int): Result<Character?> = runCatching {
        val page = id / DEFAULT_PAGE_SIZE
        val result = apiSource.getCharactersPage(page, DEFAULT_PAGE_SIZE)
        val startIndex = page * DEFAULT_PAGE_SIZE
        val list = result.items.mapIndexed { index, dto -> dto.toDomain(startIndex + index) }
        list.find { it.id == id }
    }
}
