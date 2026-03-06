package com.abilash.gotcharacters.di

import com.abilash.gotcharacters.data.api.CharacterApi
import com.abilash.gotcharacters.data.api.CharacterApiSource
import com.abilash.gotcharacters.data.repository.CharacterRepositoryImpl
import com.abilash.gotcharacters.domain.repository.CharacterRepository
import com.abilash.gotcharacters.domain.usecase.GetCharacterByIdUseCase
import com.abilash.gotcharacters.domain.usecase.GetCharactersUseCase
import io.ktor.client.HttpClient
import org.koin.dsl.module

/**
 * Application-wide Koin module.
 * HttpClient and API use [API_BASE_URL] and [getApiAuthHeader] (auth from platform, not in code).
 */
val appModule = module {
    single<HttpClient> { createHttpClient() }
    single<CharacterApiSource> {
        CharacterApi(get(), API_BASE_URL, getApiAuthHeader())
    }
    single<CharacterRepository> { CharacterRepositoryImpl(get()) }
    factory { GetCharactersUseCase(get()) }
    factory { GetCharacterByIdUseCase(get()) }
}
