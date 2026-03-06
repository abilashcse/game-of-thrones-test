package com.abilash.gotcharacters.data.api

import com.abilash.gotcharacters.data.dto.CharacterDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header

/**
 * Ktor-based implementation of [CharacterApiSource].
 * Uses configurable base URL and optional auth header.
 * The [HttpClient] must have ContentNegotiation installed with Json (e.g. in DI).
 */
class CharacterApi(
    private val httpClient: HttpClient,
    private val baseUrl: String,
    private val authHeaderValue: String? = null,
) : CharacterApiSource {

    override suspend fun getCharacters(): List<CharacterDto> {
        val url = baseUrl.trimEnd('/') + "/characters"
        return httpClient.get(url) {
            authHeaderValue?.let { header("Authorization", it) }
        }.body()
    }
}
