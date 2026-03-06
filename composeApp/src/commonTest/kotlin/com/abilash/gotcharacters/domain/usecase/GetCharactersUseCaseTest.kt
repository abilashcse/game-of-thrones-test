package com.abilash.gotcharacters.domain.usecase

import com.abilash.gotcharacters.domain.entity.Character
import com.abilash.gotcharacters.domain.repository.CharacterRepository
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

class GetCharactersUseCaseTest {

    @Test
    fun invoke_returnsCharactersFromRepository() = runBlocking {
        val characters = listOf(
            Character(id = "1", name = "Eddard Stark", culture = "Northmen"),
            Character(id = "2", name = "Jon Snow", culture = "Northmen"),
        )
        val fakeRepository = object : CharacterRepository {
            override suspend fun getCharacters(): List<Character> = characters
            override suspend fun getCharacterById(id: String): Character? = characters.find { it.id == id }
        }
        val useCase = GetCharactersUseCase(fakeRepository)

        val result = useCase()

        assertEquals(characters, result)
    }

    @Test
    fun invoke_returnsEmptyListWhenRepositoryReturnsEmpty() = runBlocking {
        val fakeRepository = object : CharacterRepository {
            override suspend fun getCharacters(): List<Character> = emptyList()
            override suspend fun getCharacterById(id: String): Character? = null
        }
        val useCase = GetCharactersUseCase(fakeRepository)

        val result = useCase()

        assertEquals(emptyList(), result)
    }
}
