package com.abilash.gotcharacters.di

import org.koin.core.context.startKoin

private var koinStarted = false

/**
 * Initializes Koin with all modules. Call from Android and iOS entry points before Compose.
 * Idempotent: safe to call multiple times; Koin is started only once.
 */
fun initKoin() {
    if (koinStarted) return
    koinStarted = true
    startKoin {
        modules(
            platformModule,
            dataModule,
            domainModule,
            viewModelModule,
        )
    }
}
