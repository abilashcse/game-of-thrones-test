package com.abilash.gotcharacters.di

import io.ktor.client.HttpClient

/**
 * Creates a platform-specific [HttpClient] with ContentNegotiation and Json.
 * Engine (OkHttp/Darwin) is provided by the actual implementation.
 */
expect fun createHttpClient(): HttpClient
