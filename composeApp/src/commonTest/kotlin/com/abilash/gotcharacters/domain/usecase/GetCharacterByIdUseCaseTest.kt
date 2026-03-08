package com.abilash.gotcharacters.domain.usecase

import com.abilash.gotcharacters.domain.entity.Character
import com.abilash.gotcharacters.domain.model.PageResult
import com.abilash.gotcharacters.domain.repository.CharacterRepository
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GetCharacterByIdUseCaseTest {

    @Test
    fun invoke_returnsCharacterWhenFound() = runBlocking {
        val character = Character(id = 1, name = "Jon Snow", culture = "Northmen", died = null)
        val fakeRepository = object : CharacterRepository {
            override suspend fun getCharactersPage(page: Int, pageSize: Int): Result<PageResult<Character>> =
                Result.success(PageResult(emptyList(), hasNext = false))
            override suspend fun getCharacterById(id: Int): Result<Character?> = Result.success(character)
        }
        val useCase = GetCharacterByIdUseCase(fakeRepository)

        val result = useCase(1)

        assertTrue(result.isSuccess)
        assertEquals(character, result.getOrNull())
    }

    @Test
    fun invoke_returnsNullWhenNotFound() = runBlocking {
        val fakeRepository = object : CharacterRepository {
            override suspend fun getCharactersPage(page: Int, pageSize: Int): Result<PageResult<Character>> =
                Result.success(PageResult(emptyList(), hasNext = false))
            override suspend fun getCharacterById(id: Int): Result<Character?> = Result.success(null)
        }
        val useCase = GetCharacterByIdUseCase(fakeRepository)

        val result = useCase(99)

        assertTrue(result.isSuccess)
        assertNull(result.getOrNull())
    }

    @Test
    fun invoke_returnsFailureWhenRepositoryFails() = runBlocking {
        val fakeRepository = object : CharacterRepository {
            override suspend fun getCharactersPage(page: Int, pageSize: Int): Result<PageResult<Character>> =
                Result.success(PageResult(emptyList(), hasNext = false))
            override suspend fun getCharacterById(id: Int): Result<Character?> =
                Result.failure(RuntimeException("Network error"))
        }
        val useCase = GetCharacterByIdUseCase(fakeRepository)

        val result = useCase(1)

        assertTrue(result.isFailure)
    }
}
