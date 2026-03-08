package com.abilash.gotcharacters.data.api

import com.abilash.gotcharacters.data.dto.CharacterDto
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.utils.io.ByteReadChannel
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CharacterApiTest {

    private val json = Json { ignoreUnknownKeys = true }

    private fun jsonBody(dtos: List<CharacterDto>): String =
        json.encodeToString(ListSerializer(CharacterDto.serializer()), dtos)

    @Test
    fun getCharactersPage_returnsPageWhenResponseSmallerThanPageSize() = runBlocking {
        val dtos = listOf(
            CharacterDto(name = "Arya", culture = "Northmen"),
            CharacterDto(name = "Sansa", culture = "Northmen"),
        )
        val mockEngine = MockEngine {
            respond(
                content = ByteReadChannel(jsonBody(dtos)),
                status = HttpStatusCode.OK,
                headers = io.ktor.http.headersOf(HttpHeaders.ContentType, "application/json")
            )
        }
        val client = HttpClient(mockEngine) {
            install(ContentNegotiation) { json(json) }
        }
        val api = CharacterApi(client, "https://api.example.com", null)

        val result = api.getCharactersPage(0, 50)

        assertEquals(2, result.items.size)
        assertEquals("Arya", result.items[0].name)
        assertEquals("Sansa", result.items[1].name)
        assertFalse(result.hasNext)
    }

    @Test
    fun getCharactersPage_cachesAndSlicesWhenResponseLargerThanPageSize() = runBlocking {
        val many = (1..55).map { i -> CharacterDto(name = "Character$i", culture = "") }
        val mockEngine = MockEngine {
            respond(
                content = ByteReadChannel(jsonBody(many)),
                status = HttpStatusCode.OK,
                headers = io.ktor.http.headersOf(HttpHeaders.ContentType, "application/json")
            )
        }
        val client = HttpClient(mockEngine) {
            install(ContentNegotiation) { json(json) }
        }
        val api = CharacterApi(client, "https://api.example.com", null)

        val page0 = api.getCharactersPage(0, 50)
        assertEquals(50, page0.items.size)
        assertTrue(page0.hasNext)

        val page1 = api.getCharactersPage(1, 50)
        assertEquals(5, page1.items.size)
        assertFalse(page1.hasNext)
    }

    @Test
    fun getCharactersPage_setsHasNextTrueWhenResponseSizeEqualsPageSize() = runBlocking {
        val exactly50 = (1..50).map { i -> CharacterDto(name = "Char$i", culture = "") }
        val mockEngine = MockEngine {
            respond(
                content = ByteReadChannel(jsonBody(exactly50)),
                status = HttpStatusCode.OK,
                headers = io.ktor.http.headersOf(HttpHeaders.ContentType, "application/json")
            )
        }
        val client = HttpClient(mockEngine) {
            install(ContentNegotiation) { json(json) }
        }
        val api = CharacterApi(client, "https://api.example.com", null)

        val result = api.getCharactersPage(0, 50)

        assertEquals(50, result.items.size)
        assertTrue(result.hasNext)
    }

    @Test
    fun getCharactersPage_returnsEmptyWhenPagePastCacheEnd() = runBlocking {
        val many = (1..55).map { i -> CharacterDto(name = "Character$i", culture = "") }
        val mockEngine = MockEngine {
            respond(
                content = ByteReadChannel(jsonBody(many)),
                status = HttpStatusCode.OK,
                headers = io.ktor.http.headersOf(HttpHeaders.ContentType, "application/json")
            )
        }
        val client = HttpClient(mockEngine) {
            install(ContentNegotiation) { json(json) }
        }
        val api = CharacterApi(client, "https://api.example.com", null)
        api.getCharactersPage(0, 50)

        val page2 = api.getCharactersPage(2, 50)

        assertTrue(page2.items.isEmpty())
        assertFalse(page2.hasNext)
    }
}
