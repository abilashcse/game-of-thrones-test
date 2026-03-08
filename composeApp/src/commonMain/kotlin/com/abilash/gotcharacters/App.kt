package com.abilash.gotcharacters

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import com.abilash.gotcharacters.presentation.screen.characterdetail.CharacterDetailScreen
import com.abilash.gotcharacters.presentation.screen.characterlist.CharacterListScreen
import com.abilash.gotcharacters.presentation.theme.GOTTheme
import com.abilash.gotcharacters.presentation.theme.GotBlack


@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun App() {
    GOTTheme {
        var selectedCharacterId by remember { mutableStateOf<Int?>(null) }
        Box(modifier = Modifier.fillMaxSize().background(GotBlack)) {
            AnimatedContent(
                targetState = selectedCharacterId,
                transitionSpec = {
                    if (targetState != null) {
                        (slideInHorizontally(tween(500)) { it } + fadeIn(tween(400)))
                            .togetherWith(slideOutHorizontally(tween(500)) { -it / 3 } + fadeOut(tween(300)))
                    } else {
                        (slideInHorizontally(tween(500)) { -it } + fadeIn(tween(400)))
                            .togetherWith(slideOutHorizontally(tween(500)) { it / 3 } + fadeOut(tween(300)))
                    }
                },
                label = "screen_transition",
            ) { id ->
                when (id) {
                    null -> CharacterListScreen(
                        onCharacterClick = { selectedCharacterId = it },
                    )
                    else -> key(id) {
                        CharacterDetailScreen(
                            characterId = id,
                            onBack = { selectedCharacterId = null },
                        )
                    }
                }
            }
        }
    }
}
