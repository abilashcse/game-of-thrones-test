package com.abilash.gotcharacters.di

import com.abilash.gotcharacters.domain.usecase.GetCharacterByIdUseCase
import com.abilash.gotcharacters.domain.usecase.GetCharactersUseCase
import org.koin.dsl.module

/**
 * Domain layer: use cases.
 */
val domainModule = module {
    factory { GetCharactersUseCase(get()) }
    factory { GetCharacterByIdUseCase(get()) }
}
