package com.abilash.gotcharacters.di

actual fun getApiAuthHeader(): String? =
    BuildSecrets.AUTH_HEADER.takeIf { it.isNotBlank() }
