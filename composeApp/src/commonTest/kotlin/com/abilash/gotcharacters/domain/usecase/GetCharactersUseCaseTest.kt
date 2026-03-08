package com.abilash.gotcharacters.domain.usecase

import com.abilash.gotcharacters.domain.entity.Character
import com.abilash.gotcharacters.domain.model.PageResult
import com.abilash.gotcharacters.domain.repository.CharacterRepository
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GetCharactersUseCaseTest {

    @Test
    fun invoke_returnsPageFromRepository() = runBlocking {
        val characters = listOf(
            Character(id = 0, name = "Eddard Stark", culture = "Northmen", died = null),
            Character(id = 1, name = "Jon Snow", culture = "Northmen", died = null),
        )
        val pageResult = PageResult(items = characters, hasNext = false)
        val fakeRepository = object : CharacterRepository {
            override suspend fun getCharactersPage(page: Int, pageSize: Int): Result<PageResult<Character>> =
                Result.success(pageResult)
            override suspend fun getCharacterById(id: Int): Result<Character?> =
                Result.success(characters.find { it.id == id })
        }
        val useCase = GetCharactersUseCase(fakeRepository)

        val result = useCase(0, 10)

        assertTrue(result.isSuccess)
        assertEquals(characters, result.getOrNull()?.items)
        assertEquals(false, result.getOrNull()?.hasNext)
    }

    @Test
    fun invoke_returnsEmptyPageWhenRepositoryReturnsEmpty() = runBlocking {
        val fakeRepository = object : CharacterRepository {
            override suspend fun getCharactersPage(page: Int, pageSize: Int): Result<PageResult<Character>> =
                Result.success(PageResult(emptyList(), hasNext = false))
            override suspend fun getCharacterById(id: Int): Result<Character?> = Result.success(null)
        }
        val useCase = GetCharactersUseCase(fakeRepository)

        val result = useCase(0, 10)

        assertTrue(result.isSuccess)
        assertEquals(emptyList(), result.getOrNull()?.items)
        assertEquals(false, result.getOrNull()?.hasNext)
    }

    @Test
    fun invoke_returnsFailureWhenRepositoryFails() = runBlocking {
        val fakeRepository = object : CharacterRepository {
            override suspend fun getCharactersPage(page: Int, pageSize: Int): Result<PageResult<Character>> =
                Result.failure(RuntimeException("Network error"))
            override suspend fun getCharacterById(id: Int): Result<Character?> = Result.success(null)
        }
        val useCase = GetCharactersUseCase(fakeRepository)

        val result = useCase(0, 10)

        assertTrue(result.isFailure)
    }
}
