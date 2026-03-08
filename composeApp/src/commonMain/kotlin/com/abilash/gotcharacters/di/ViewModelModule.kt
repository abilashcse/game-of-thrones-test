package com.abilash.gotcharacters.di

import com.abilash.gotcharacters.presentation.viewmodel.CharacterDetailViewModel
import com.abilash.gotcharacters.presentation.viewmodel.CharacterListViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/**
 * Presentation layer: ViewModels.
 */
val viewModelModule = module {
    viewModelOf(::CharacterListViewModel)
    viewModelOf(::CharacterDetailViewModel)
}
