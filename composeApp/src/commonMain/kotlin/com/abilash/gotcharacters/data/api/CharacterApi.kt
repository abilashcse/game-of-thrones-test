package com.abilash.gotcharacters.data.api

import com.abilash.gotcharacters.data.dto.CharacterDto
import com.abilash.gotcharacters.domain.model.PageResult
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter

/**
 * Ktor-based implementation of [CharacterApiSource].
 * Uses configurable base URL and optional auth header.
 * The [HttpClient] must have ContentNegotiation installed with Json (e.g. in DI).
 *
 * Requests use ?page= and &limit= for pagination. If the backend returns the full list
 * (unpaginated), the first response is cached and subsequent pages are sliced from it.
 */
class CharacterApi(
    private val httpClient: HttpClient,
    private val baseUrl: String,
    private val authHeaderValue: String? = null,
) : CharacterApiSource {

    private var fullListCache: List<CharacterDto>? = null

    override suspend fun getCharactersPage(page: Int, pageSize: Int): PageResult<CharacterDto> {
        val cache = fullListCache
        if (cache != null) {
            val start = page * pageSize
            if (start >= cache.size) {
                return PageResult(items = emptyList(), hasNext = false)
            }
            val items = cache.drop(start).take(pageSize)
            return PageResult(
                items = items,
                hasNext = start + items.size < cache.size,
            )
        }

        val url = baseUrl.trimEnd('/') + "/characters"
        val list = httpClient.get(url) {
            authHeaderValue?.let { header("Authorization", it) }
            parameter("page", page)
            parameter("limit", pageSize)
        }.body<List<CharacterDto>>()

        return if (list.size > pageSize) {
            fullListCache = list
            val start = page * pageSize
            val items = list.drop(start).take(pageSize)
            PageResult(
                items = items,
                hasNext = start + items.size < list.size,
            )
        } else {
            PageResult(
                items = list,
                hasNext = list.size == pageSize,
            )
        }
    }
}
