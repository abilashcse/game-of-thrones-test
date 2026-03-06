package com.abilash.gotcharacters.data.repository

import com.abilash.gotcharacters.data.api.CharacterApiSource
import com.abilash.gotcharacters.data.dto.CharacterDto
import com.abilash.gotcharacters.domain.entity.Character
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CharacterRepositoryImplTest {

    @Test
    fun getCharacters_returnsMappedListFromApi() {
        runBlocking {
            val dtos = listOf(
                CharacterDto(name = "Eddard Stark", culture = "Northmen"),
                CharacterDto(name = "Jon Snow", culture = "Northmen"),
            )
            val fakeApi = object : CharacterApiSource {
                override suspend fun getCharacters(): List<CharacterDto> = dtos
            }
            val repository = CharacterRepositoryImpl(fakeApi)

            val result = repository.getCharacters()

            assertTrue(result.isSuccess)
            val list = result.getOrNull()!!
            assertEquals(2, list.size)
            assertEquals("0", list[0].id)
            assertEquals("Eddard Stark", list[0].name)
            assertEquals("1", list[1].id)
            assertEquals("Jon Snow", list[1].name)
        }
    }

    @Test
    fun getCharacters_returnsFailureWhenApiThrows() {
        runBlocking {
            val fakeApi = object : CharacterApiSource {
                override suspend fun getCharacters(): List<CharacterDto> = throw RuntimeException("Network error")
            }
            val repository = CharacterRepositoryImpl(fakeApi)

            val result = repository.getCharacters()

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
                override suspend fun getCharacters(): List<CharacterDto> = dtos
            }
            val repository = CharacterRepositoryImpl(fakeApi)

            val result = repository.getCharacterById("1")

            assertTrue(result.isSuccess)
            assertEquals("Jon Snow", result.getOrNull()?.name)
        }
    }

    @Test
    fun getCharacterById_returnsNullWhenNotFound() {
        runBlocking {
            val fakeApi = object : CharacterApiSource {
                override suspend fun getCharacters(): List<CharacterDto> = emptyList()
            }
            val repository = CharacterRepositoryImpl(fakeApi)

            val result = repository.getCharacterById("99")

            assertTrue(result.isSuccess)
            assertNull(result.getOrNull())
        }
    }
}
