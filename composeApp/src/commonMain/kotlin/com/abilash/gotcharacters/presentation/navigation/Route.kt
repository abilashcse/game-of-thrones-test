package com.abilash.gotcharacters.presentation.navigation

/**
 * Navigation routes for the app.
 */
sealed class Route {
    data object List : Route()
    data class Detail(val characterId: Int) : Route()
}
