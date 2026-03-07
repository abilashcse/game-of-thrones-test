package com.abilash.gotcharacters.di

import io.ktor.client.HttpClient
import org.koin.dsl.module

/**
 * Platform-specific bindings. HttpClient is created via expect/actual [createHttpClient].
 */
val platformModule = module {
    single<HttpClient> { createHttpClient() }
}
