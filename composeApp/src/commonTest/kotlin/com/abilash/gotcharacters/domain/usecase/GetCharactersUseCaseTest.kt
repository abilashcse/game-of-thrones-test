package com.abilash.gotcharacters.domain.usecase

import com.abilash.gotcharacters.domain.entity.Character
import com.abilash.gotcharacters.domain.repository.CharacterRepository
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GetCharactersUseCaseTest {

    @Test
    fun invoke_returnsCharactersFromRepository() = runBlocking {
        val characters = listOf(
            Character(id = "1", name = "Eddard Stark", culture = "Northmen"),
            Character(id = "2", name = "Jon Snow", culture = "Northmen"),
        )
        val fakeRepository = object : CharacterRepository {
            override suspend fun getCharacters(): Result<List<Character>> = Result.success(characters)
            override suspend fun getCharacterById(id: String): Result<Character?> = Result.success(characters.find { it.id == id })
        }
        val useCase = GetCharactersUseCase(fakeRepository)

        val result = useCase()

        assertTrue(result.isSuccess)
        assertEquals(characters, result.getOrNull())
    }

    @Test
    fun invoke_returnsEmptyListWhenRepositoryReturnsEmpty() = runBlocking {
        val fakeRepository = object : CharacterRepository {
            override suspend fun getCharacters(): Result<List<Character>> = Result.success(emptyList())
            override suspend fun getCharacterById(id: String): Result<Character?> = Result.success(null)
        }
        val useCase = GetCharactersUseCase(fakeRepository)

        val result = useCase()

        assertTrue(result.isSuccess)
        assertEquals(emptyList(), result.getOrNull())
    }
}
