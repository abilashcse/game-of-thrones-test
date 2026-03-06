package com.abilash.gotcharacters.di

/**
 * API base URL (not secret). Auth header is provided by platform via [getApiAuthHeader].
 */
const val API_BASE_URL = "https://yj8ke8qonl.execute-api.eu-west-1.amazonaws.com"

/**
 * Returns the auth header value from platform (e.g. BuildConfig on Android).
 * Never store the token in common code.
 */
expect fun getApiAuthHeader(): String?
