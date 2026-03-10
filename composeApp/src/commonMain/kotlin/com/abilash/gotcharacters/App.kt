package com.abilash.gotcharacters

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import com.abilash.gotcharacters.presentation.components.GotHeader
import com.abilash.gotcharacters.presentation.navigation.Route
import com.abilash.gotcharacters.presentation.navigation.rememberNavController
import com.abilash.gotcharacters.presentation.screen.characterdetail.CharacterDetailScreen
import com.abilash.gotcharacters.presentation.screen.characterlist.CharacterListScreen
import com.abilash.gotcharacters.presentation.theme.GOTTheme
import com.abilash.gotcharacters.presentation.theme.GotBlack

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun App() {
    GOTTheme {
        val navController = rememberNavController()
        val currentRoute = navController.backStack.last()

        Column(modifier = Modifier.fillMaxSize().background(GotBlack)) {
            GotHeader()

            AnimatedContent(
                targetState = currentRoute,
                transitionSpec = {
                    when {
                        targetState is Route.Detail && initialState is Route.List ->
                            (slideInHorizontally(tween(500)) { it } + fadeIn(tween(400)))
                                .togetherWith(slideOutHorizontally(tween(500)) { -it / 3 } + fadeOut(tween(300)))
                        initialState is Route.Detail && targetState is Route.List ->
                            (slideInHorizontally(tween(500)) { -it } + fadeIn(tween(400)))
                                .togetherWith(slideOutHorizontally(tween(500)) { it / 3 } + fadeOut(tween(300)))
                        else -> fadeIn(tween(300)).togetherWith(fadeOut(tween(200)))
                    }
                },
                label = "screen_transition",
            ) { route ->
                when (route) {
                    is Route.List -> CharacterListScreen(
                        onCharacterClick = { navController.navigate(Route.Detail(it)) },
                    )
                    is Route.Detail -> key(route.characterId) {
                        CharacterDetailScreen(
                            characterId = route.characterId,
                            onBack = { navController.popBackStack() },
                        )
                    }
                }
            }
        }
    }
}
