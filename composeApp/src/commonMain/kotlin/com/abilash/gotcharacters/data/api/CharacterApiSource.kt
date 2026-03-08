package com.abilash.gotcharacters.data.api

import com.abilash.gotcharacters.data.dto.CharacterDto
import com.abilash.gotcharacters.domain.model.PageResult

/**
 * Data source interface for character API.
 * Implementation is isolated (e.g. Ktor client) for testability.
 *
 * [getCharactersPage] supports large lists: request one page at a time.
 * If the backend does not support pagination, the implementation may return
 * the full list as the first page and set [PageResult.hasNext] to false,
 * or slice a cached full response into pages.
 */
interface CharacterApiSource {

    /**
     * Fetches one page of characters.
     * @param page 0-based page index.
     * @param pageSize Number of items per page.
     * @return [PageResult] with items for this page and whether more pages exist.
     */
    suspend fun getCharactersPage(page: Int, pageSize: Int): PageResult<CharacterDto>
}
