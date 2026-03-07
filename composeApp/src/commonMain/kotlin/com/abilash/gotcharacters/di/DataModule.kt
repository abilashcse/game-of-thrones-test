package com.abilash.gotcharacters.di

import com.abilash.gotcharacters.data.api.CharacterApi
import com.abilash.gotcharacters.data.api.CharacterApiSource
import com.abilash.gotcharacters.data.repository.CharacterRepositoryImpl
import com.abilash.gotcharacters.domain.repository.CharacterRepository
import org.koin.dsl.module

/**
 * Data layer: API source and repository implementation.
 */
val dataModule = module {
    single<CharacterApiSource> {
        CharacterApi(get(), API_BASE_URL, getApiAuthHeader())
    }
    single<CharacterRepository> { CharacterRepositoryImpl(get()) }
}
