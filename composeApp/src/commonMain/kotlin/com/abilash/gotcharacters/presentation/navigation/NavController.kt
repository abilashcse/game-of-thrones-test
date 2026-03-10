package com.abilash.gotcharacters.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember

/**
 * Simple nav controller that maintains a back stack of [Route]s.
 * Current screen is the last entry in the stack.
 */
class NavController(initial: Route) {
    private val _backStack = mutableStateListOf(initial)

    val currentRoute: Route
        get() = _backStack.last()

    val backStack: List<Route>
        get() = _backStack

    fun navigate(route: Route) {
        _backStack.add(route)
    }

    fun popBackStack(): Boolean {
        if (_backStack.size <= 1) return false
        _backStack.removeAt(_backStack.size - 1)
        return true
    }
}

@Composable
fun rememberNavController(initial: Route = Route.List): NavController = remember(initial) {
    NavController(initial)
}
