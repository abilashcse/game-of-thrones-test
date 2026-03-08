package com.abilash.gotcharacters.data.repository

import com.abilash.gotcharacters.data.api.CharacterApiSource
import com.abilash.gotcharacters.data.dto.CharacterDto
import com.abilash.gotcharacters.domain.model.PageResult
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CharacterRepositoryImplTest {

    @Test
    fun getCharactersPage_returnsMappedPageFromApi() {
        runBlocking {
            val dtos = listOf(
                CharacterDto(name = "Eddard Stark", culture = "Northmen"),
                CharacterDto(name = "Jon Snow", culture = "Northmen"),
            )
            val fakeApi = object : CharacterApiSource {
                override suspend fun getCharactersPage(page: Int, pageSize: Int): PageResult<CharacterDto> =
                    PageResult(items = dtos, hasNext = false)
            }
            val repository = CharacterRepositoryImpl(fakeApi)

            val result = repository.getCharactersPage(0, 10)

            assertTrue(result.isSuccess)
            val page = result.getOrNull()!!
            assertEquals(2, page.items.size)
            assertEquals(0, page.items[0].id)
            assertEquals("Eddard Stark", page.items[0].name)
            assertEquals(1, page.items[1].id)
            assertEquals("Jon Snow", page.items[1].name)
            assertTrue(!page.hasNext)
        }
    }

    @Test
    fun getCharactersPage_returnsFailureWhenApiThrows() {
        runBlocking {
            val fakeApi = object : CharacterApiSource {
                override suspend fun getCharactersPage(page: Int, pageSize: Int): PageResult<CharacterDto> =
                    throw RuntimeException("Network error")
            }
            val repository = CharacterRepositoryImpl(fakeApi)

            val result = repository.getCharactersPage(0, 10)

            assertTrue(result.isFailure)
            assertNotNull(result.exceptionOrNull())
        }
    }

    @Test
    fun getCharacterById_returnsCharacterWhenFound() {
        runBlocking {
            val dtos = listOf(
                CharacterDto(name = "Eddard Stark"),
                CharacterDto(name = "Jon Snow"),
            )
            val fakeApi = object : CharacterApiSource {
                override suspend fun getCharactersPage(page: Int, pageSize: Int): PageResult<CharacterDto> =
                    PageResult(items = dtos, hasNext = false)
            }
            val repository = CharacterRepositoryImpl(fakeApi)

            val result = repository.getCharacterById(1)

            assertTrue(result.isSuccess)
            assertEquals("Jon Snow", result.getOrNull()?.name)
        }
    }

    @Test
    fun getCharacterById_returnsNullWhenNotFound() {
        runBlocking {
            val fakeApi = object : CharacterApiSource {
                override suspend fun getCharactersPage(page: Int, pageSize: Int): PageResult<CharacterDto> =
                    PageResult(items = emptyList(), hasNext = false)
            }
            val repository = CharacterRepositoryImpl(fakeApi)

            val result = repository.getCharacterById(99)

            assertTrue(result.isSuccess)
            assertNull(result.getOrNull())
        }
    }

    @Test
    fun getCharactersPage_usesStartIndexForPageOne() {
        runBlocking {
            val dtos = listOf(
                CharacterDto(name = "Page two a", culture = ""),
                CharacterDto(name = "Page two b", culture = ""),
            )
            val fakeApi = object : CharacterApiSource {
                override suspend fun getCharactersPage(page: Int, pageSize: Int): PageResult<CharacterDto> =
                    if (page == 1) PageResult(items = dtos, hasNext = false) else PageResult(emptyList(), hasNext = true)
            }
            val repository = CharacterRepositoryImpl(fakeApi)

            val result = repository.getCharactersPage(1, 50)

            assertTrue(result.isSuccess)
            val page = result.getOrNull()!!
            assertEquals(2, page.items.size)
            assertEquals(50, page.items[0].id)
            assertEquals(51, page.items[1].id)
            assertEquals("Page two a", page.items[0].name)
        }
    }
}
