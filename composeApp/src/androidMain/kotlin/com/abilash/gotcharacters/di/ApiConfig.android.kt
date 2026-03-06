package com.abilash.gotcharacters.di

actual fun getApiAuthHeader(): String? =
    com.abilash.gotcharacters.BuildConfig.API_AUTH_HEADER.takeIf { it.isNotBlank() }
